// Task: Refactor the Java code below using Extract Method while preserving behavior.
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
import org.hibernate.event.spi.PostDeleteEvent;
import org.hibernate.event.spi.PostDeleteEventListener;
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

/**
 * Defines the default post delete event listener used by hibernate for deleting entities
 * in response to generated delete events.
 *
 * @author Steve Ebersole
 */
public class DefaultPostDeleteEventListener implements PostDeleteEventListener {
    private static final CoreMessageLogger LOG = CoreLogging.messageLogger( DefaultPostDeleteEventListener.class );

    public void onPostDelete(PostDeleteEvent event) throws HibernateException {
        final EventSource source = event.getSession();
        final PersistenceContext persistenceContext = source.getPersistenceContextInternal();
        final Object object = event.getObject();
        if (persistenceContext.reassociateIfUninitializedProxy(object)) {
            final boolean isTransient = isTransient(event, source, object);

            final LazyInitializer lazyInitializer = HibernateProxy.extractLazyInitializer(object);
            final EntityPersister persister = source.getEntityPersister(lazyInitializer.getEntityName(), object);
            Object id = persister.getIdentifier(object, event.getSession());

            final Object result = source.getLoadQueryInfluencers().fromInternalFetchProfile(
                    CascadingFetchProfile.DELETE,
                    () -> doPostDelete(event, source, null, null, persister, lazyInitializer, id, persistenceContext)
            );
            UnresolvableObjectException.throwIfNull(result, id, persister.getEntityName());

            if (isTransient) {
                source.setReadOnly(object, source.isDefaultReadOnly());
            }
        } else {
            final Object entity = persistenceContext.unproxyAndReassociate(object);
            final EntityEntry entry = persistenceContext.getEntry(entity);
            if (entry != null) {
                final EntityPersister persister = entry.getPersister();
                final Object id = entry.getId();

                // cascade the delete prior to deleting this entity
                Cascade.cascade(
                        CascadingActions.DELETE,
                        CascadePoint.BEFORE_DELETE,
                        source,
                        persister,
                        object,
                        null
                );

                final EntityKey key = source.generateEntityKey(id, persister);
                persistenceContext.removeEntity(key);
                if (persister.hasCollections()) {
                    new EvictVisitor(source, object).process(object, persister);
                }

                evictEntity(object, persister, id, source);
                evictCachedCollections(persister, id, source);
            }
        }
    }

    private static boolean isTransient(PostDeleteEvent event, EventSource source, Object object) {
        final String entityName = event.getEntityName();
        return entityName != null ? !source.contains(entityName, object) : !source.contains(object);
    }

    private static void evictEntity(Object object, EntityPersister persister, Object id, EventSource source) {
        if (persister.canWriteToCache()) {
            Object previousVersion = null;
            if (persister.isVersionPropertyGenerated()) {
                // we need to grab the version value from the entity, otherwise
                // we have issues with generated-version entities that may have
                // multiple actions queued during the same flush
                previousVersion = persister.getVersion(object);
            }
            final EntityDataAccess cache = persister.getCacheAccessStrategy();
            final Object ck = cache.generateCacheKey(
                    id,
                    persister,
                    source.getFactory(),
                    source.getTenantIdentifier()
            );
            final SoftLock lock = cache.lockItem(source, ck, previousVersion);
            cache.remove(source, ck);
            source.getActionQueue().registerProcess((success, session) -> cache.unlockItem(session, ck, lock));
        }
    }

    private static void evictCachedCollections(EntityPersister persister, Object id, EventSource source) {
        evictCachedCollections(persister.getPropertyTypes(), id, source);
    }

    private static void evictCachedCollections(Type[] types, Object id, EventSource source) {
        final ActionQueue actionQueue = source.getActionQueue();
        final SessionFactoryImplementor factory = source.getFactory();
        final MappingMetamodelImplementor metamodel = factory.getRuntimeMetamodels().getMappingMetamodel();
        for (Type type : types) {
            if (type.isCollectionType()) {
                final String role = ((CollectionType) type).getRole();
                final CollectionPersister collectionPersister = metamodel.getCollectionDescriptor(role);
                if (collectionPersister.hasCache()) {
                    final CollectionDataAccess cache = collectionPersister.getCacheAccessStrategy();
                    final Object ck = cache.generateCacheKey(
                            id,
                            collectionPersister,
                            factory,
                            source.getTenantIdentifier()
                    );
                    final SoftLock lock = cache.lockItem(source, ck, null);
                    cache.remove(source, ck);
                    actionQueue.registerProcess((success, session) -> cache.unlockItem(session, ck, lock));
                }
            } else if (type.isComponentType()) {
                final CompositeType compositeType = (CompositeType) type;
                evictCachedCollections(compositeType.getSubtypes(), id, source);
            }
        }
    }

    private static Object doPostDelete(
            PostDeleteEvent event,
            EventSource source,
            Object object,
            EntityEntry entry,
            EntityPersister persister,
            LazyInitializer lazyInitializer,
            Object id,
            PersistenceContext persistenceContext) {
        // Handle the requested lock-mode (if one) in relation to the entry's (if one) current lock-mode
        LockOptions lockOptionsToUse = event.getLockOptions();
        final LockMode requestedLockMode = lockOptionsToUse.getLockMode();
        final LockMode postDeleteLockMode;
        if (entry != null) {
            final LockMode currentLockMode = entry.getLockMode();
            if (currentLockMode.greaterThan(requestedLockMode)) {
                // the requested lock-mode is less restrictive than the current one
                // - pass along the current lock-mode (after accounting for WRITE)
                lockOptionsToUse = event.getLockOptions().makeCopy();
                if (currentLockMode == LockMode.WRITE
                        || currentLockMode == LockMode.PESSIMISTIC_WRITE
                        || currentLockMode == LockMode.PESSIMISTIC_READ) {
                    // our transaction should already hold the exclusive lock on
                    // the underlying row - so READ should be sufficient.
                    //
                    // in fact, this really holds true for any current lock-mode that indicates we
                    // hold an exclusive lock on the underlying row - but we *need* to handle
                    // WRITE specially because the Loader/Locker mechanism does not allow for WRITE
                    // locks
                    lockOptionsToUse.setLockMode(LockMode.READ);
                    // and prepare to reset the entry lock-mode to the previous lock mode after
                    // the delete completes
                    postDeleteLockMode = currentLockMode;
                } else {
                    lockOptionsToUse.setLockMode(currentLockMode);
                    postDeleteLockMode = null;
                }
            } else {
                postDeleteLockMode = null;
            }
        } else {
            postDeleteLockMode = null;
        }

        final Object result = persister.load(id, object, lockOptionsToUse, source);
        if (result != null) {
            // apply `postDeleteLockMode`, if needed
            if (postDeleteLockMode != null) {
                // if we get here, there was a previous entry, and we need to re-set its lock-mode
                // - however, the delete operation actually creates a new entry, so get it
                persistenceContext.getEntry(result).setLockMode(postDeleteLockMode);
            }

            source.setReadOnly(result, isReadOnly(entry, persister, lazyInitializer, source));
        }
        return result;
    }

    private static boolean isReadOnly(
            EntityEntry entry,
            EntityPersister persister,
            LazyInitializer lazyInitializer,
            EventSource source) {
        // Keep the same read-only/modifiable setting for the entity that it had before delete;
        // If it was transient, then set it to the default for the source.
        if (!persister.isMutable()) {
            return true;
        } else if (entry != null) {
            return entry.isReadOnly();
        } else if (lazyInitializer != null) {
            return lazyInitializer.isReadOnly();
        } else {
            return source.isDefaultReadOnly();
        }
    }
}

// Refactored Java code  (Extract Method):
```java