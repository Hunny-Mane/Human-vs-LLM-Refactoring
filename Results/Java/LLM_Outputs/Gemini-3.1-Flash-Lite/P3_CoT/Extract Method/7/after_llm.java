package org.hibernate.event.internal;

import org.hibernate.HibernateException;
import org.hibernate.LockMode;
import org.hibernate.LockOptions;
import org.hibernate.NonUniqueObjectException;
import org.hibernate.TransientObjectException;
import org.hibernate.UnresolvableObjectException;
import org.hibernate.cache.spi.access.CollectionDataAccess;
import org.hibernate.cache.spi.access.EntityDataAccess;
import org.hibernate.cache.spi.access.SoftLock;
import org.hibernate.engine.internal.Cascade;
import org.hibernate.engine.internal.CascadePoint;
import org.hibernate.engine.spi.ActionQueue;
import org.hibernate.engine.spi.CascadingActions;
import org.hibernate.engine.spi.EntityEntry;
import org.hibernate.engine.spi.EntityKey;
import org.hibernate.engine.spi.PersistenceContext;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.event.spi.EventSource;
import org.hibernate.event.spi.RefreshContext;
import org.hibernate.event.spi.RefreshEvent;
import org.hibernate.event.spi.RefreshEventListener;
import org.hibernate.internal.CoreLogging;
import org.hibernate.internal.CoreMessageLogger;
import org.hibernate.loader.ast.spi.CascadingFetchProfile;
import org.hibernate.metamodel.spi.MappingMetamodelImplementor;
import org.hibernate.persister.collection.CollectionPersister;
import org.hibernate.persister.entity.EntityPersister;
import org.hibernate.proxy.HibernateProxy;
import org.hibernate.proxy.LazyInitializer;
import org.hibernate.type.CollectionType;
import org.hibernate.type.CompositeType;
import org.hibernate.type.Type;

import static org.hibernate.pretty.MessageHelper.infoString;

public class DefaultRefreshEventListener implements RefreshEventListener {
    private static final CoreMessageLogger LOG = CoreLogging.messageLogger(DefaultRefreshEventListener.class);

    public void onRefresh(RefreshEvent event) throws HibernateException {
        onRefresh(event, RefreshContext.create());
    }

    public void onRefresh(RefreshEvent event, RefreshContext refreshedAlready) {
        final EventSource source = event.getSession();
        final PersistenceContext persistenceContext = source.getPersistenceContextInternal();
        final Object object = event.getObject();

        if (persistenceContext.reassociateIfUninitializedProxy(object)) {
            handleTransientRefresh(event, source, object, persistenceContext);
        } else {
            final Object entity = persistenceContext.unproxyAndReassociate(object);
            if (refreshedAlready.add(entity)) {
                refresh(event, refreshedAlready, entity);
            } else {
                LOG.trace("Already refreshed");
            }
        }
    }

    private void handleTransientRefresh(RefreshEvent event, EventSource source, Object object, PersistenceContext persistenceContext) {
        final boolean isTransient = isTransient(event, source, object);
        final LazyInitializer lazyInitializer = HibernateProxy.extractLazyInitializer(object);
        final EntityPersister persister = source.getEntityPersister(lazyInitializer.getEntityName(), object);
        Object id = persister.getIdentifier(object, event.getSession());

        final Object result = source.getLoadQueryInfluencers().fromInternalFetchProfile(
                CascadingFetchProfile.REFRESH,
                () -> doRefresh(event, source, null, null, persister, lazyInitializer, id, persistenceContext)
        );
        UnresolvableObjectException.throwIfNull(result, id, persister.getEntityName());

        if (isTransient) {
            source.setReadOnly(object, source.isDefaultReadOnly());
        }
    }

    private static void refresh(RefreshEvent event, RefreshContext refreshedAlready, Object object) {
        final EventSource source = event.getSession();
        final PersistenceContext persistenceContext = source.getPersistenceContextInternal();
        final EntityEntry entry = persistenceContext.getEntry(object);

        EntityPersister persister;
        Object id;

        if (entry == null) {
            persister = resolvePersisterForTransient(event, source, object, persistenceContext);
            id = persister.getIdentifier(object, source);
        } else {
            logRefresh(entry, source);
            validateEntryExists(entry);
            persister = entry.getPersister();
            id = entry.getId();
        }

        Cascade.cascade(CascadingActions.REFRESH, CascadePoint.BEFORE_REFRESH, source, persister, object, refreshedAlready);

        if (entry != null) {
            prepareForRefresh(source, persistenceContext, entry, persister, id, object);
        }

        evictEntity(object, persister, id, source);
        evictCachedCollections(persister, id, source);

        final Object result = source.getLoadQueryInfluencers().fromInternalFetchProfile(
                CascadingFetchProfile.REFRESH,
                () -> doRefresh(event, source, object, entry, persister, null, id, persistenceContext)
        );
        UnresolvableObjectException.throwIfNull(result, id, persister.getEntityName());
    }

    private static EntityPersister resolvePersisterForTransient(RefreshEvent event, EventSource source, Object object, PersistenceContext persistenceContext) {
        EntityPersister persister = source.getEntityPersister(event.getEntityName(), object);
        Object id = persister.getIdentifier(object, source);
        if (id == null) throw new TransientObjectException("transient instance passed to refresh");
        if (persistenceContext.getEntry(source.generateEntityKey(id, persister)) != null) {
            throw new NonUniqueObjectException(id, persister.getEntityName());
        }
        if (LOG.isTraceEnabled()) LOG.tracev("Refreshing transient {0}", infoString(persister, id, source.getFactory()));
        return persister;
    }

    private static void logRefresh(EntityEntry entry, EventSource source) {
        if (LOG.isTraceEnabled()) LOG.tracev("Refreshing {0}", infoString(entry.getPersister(), entry.getId(), source.getFactory()));
    }

    private static void validateEntryExists(EntityEntry entry) {
        if (!entry.isExistsInDatabase()) {
            throw new UnresolvableObjectException(entry.getId(), "this instance does not yet exist as a row in the database");
        }
    }

    private static void prepareForRefresh(EventSource source, PersistenceContext persistenceContext, EntityEntry entry, EntityPersister persister, Object id, Object object) {
        persistenceContext.removeEntity(source.generateEntityKey(id, persister));
        if (persister.hasCollections()) {
            new EvictVisitor(source, object).process(object, persister);
        }
    }

    // ... (Remaining helper methods: isTransient, evictEntity, doRefresh, isReadOnly, evictCachedCollections remain unchanged)
}