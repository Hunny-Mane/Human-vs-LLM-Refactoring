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

/**
 * Defines the default refresh event listener used by hibernate for refreshing entities
 * in response to generated refresh events.
 *
 * @author Steve Ebersole
 */
public class DefaultRefreshEventListener implements RefreshEventListener {
    private static final CoreMessageLogger LOG = CoreLogging.messageLogger( DefaultRefreshEventListener.class );

    public void onRefresh(RefreshEvent event) throws HibernateException {
        onRefresh( event, RefreshContext.create() );
    }

    /**
     * Handle the given refresh event.
     *
     * @param event The refresh event to be handled.
     */
    public void onRefresh(RefreshEvent event, RefreshContext refreshedAlready) {
        final EventSource source = event.getSession();
        final PersistenceContext persistenceContext = source.getPersistenceContextInternal();
        final Object object = event.getObject();
        if ( persistenceContext.reassociateIfUninitializedProxy( object ) ) {
            handleUninitializedProxyRefresh(event, source, persistenceContext, object);
        }
        else {
            handleInitializedProxyRefresh(event, refreshedAlready, source, persistenceContext, object);
        }
    }

    private static void handleUninitializedProxyRefresh(RefreshEvent event, EventSource source, PersistenceContext persistenceContext, Object object) {
        final boolean isTransient = isTransient( event, source, object );

        final LazyInitializer lazyInitializer = HibernateProxy.extractLazyInitializer( object );
        final EntityPersister persister = source.getEntityPersister( lazyInitializer.getEntityName(), object );
        Object id = persister.getIdentifier( object, event.getSession() );

        final Object result = source.getLoadQueryInfluencers().fromInternalFetchProfile(
                CascadingFetchProfile.REFRESH,
                () -> doRefresh(event, source, null, null, persister, lazyInitializer, id, persistenceContext)
        );
        UnresolvableObjectException.throwIfNull( result, id, persister.getEntityName() );

        if ( isTransient  ) {
            source.setReadOnly( object, source.isDefaultReadOnly() );
        }
    }

    private static void handleInitializedProxyRefresh(RefreshEvent event, RefreshContext refreshedAlready, EventSource source, PersistenceContext persistenceContext, Object object) {
        final Object entity = persistenceContext.unproxyAndReassociate( object );
        if ( refreshedAlready.add( entity) ) {
            refresh( event, refreshedAlready, entity );
        }
        else {
            LOG.trace( "Already refreshed" );
        }
    }

    private static boolean isTransient(RefreshEvent event, EventSource source, Object object) {
        final String entityName = event.getEntityName();
        return entityName != null ? !source.contains( entityName, object) : !source.contains(object);
    }

    private static void refresh(RefreshEvent event, RefreshContext refreshedAlready, Object object) {
        final EventSource source = event.getSession();
        final PersistenceContext persistenceContext = source.getPersistenceContextInternal();
        final EntityEntry entry = persistenceContext.getEntry( object );

        final EntityPersister persister;
        final Object id;
        if ( entry == null ) {
            EntityIdentifierAndPersister info = getEntityIdentifierAndPersisterForTransient(event, source, object, persistenceContext);
            persister = info.persister;
            id = info.id;
        }
        else {
            EntityIdentifierAndPersister info = getEntityIdentifierAndPersisterForExisting(entry, source);
            persister = info.persister;
            id = info.id;
        }

        // cascade the refresh prior to refreshing this entity
        Cascade.cascade(
                CascadingActions.REFRESH,
                CascadePoint.BEFORE_REFRESH,
                source,
                persister,
                object,
                refreshedAlready
        );

        if ( entry != null ) {
            final EntityKey key = source.generateEntityKey( id, persister );
            persistenceContext.removeEntity( key );
            if ( persister.hasCollections() ) {
                new EvictVisitor( source, object ).process( object, persister );
            }
        }

        evictEntity( object, persister, id, source );
        evictCachedCollections( persister, id, source );

        final Object result = source.getLoadQueryInfluencers().fromInternalFetchProfile(
                CascadingFetchProfile.REFRESH,
                () -> doRefresh(event, source, object, entry, persister, null, id, persistenceContext)
        );
        UnresolvableObjectException.throwIfNull( result, id, persister.getEntityName() );
    }

    private static class EntityIdentifierAndPersister {
        final EntityPersister persister;
        final Object id;

        private EntityIdentifierAndPersister(EntityPersister persister, Object id) {
            this.persister = persister;
            this.id = id;
        }
    }

    private static EntityIdentifierAndPersister getEntityIdentifierAndPersisterForTransient(RefreshEvent event, EventSource source, Object object, PersistenceContext persistenceContext) {
        //refresh() does not pass an entityName
        EntityPersister persister = source.getEntityPersister( event.getEntityName(), object );
        Object id = persister.getIdentifier( object, event.getSession() );
        if ( id == null ) {
            throw new TransientObjectException( "transient instance passed to refresh");
        }
        if ( LOG.isTraceEnabled() ) {
            LOG.tracev(
                    "Refreshing transient {0}",
                    infoString( persister, id, source.getFactory() )
            );
        }
        if ( persistenceContext.getEntry( source.generateEntityKey( id, persister ) ) != null ) {
            throw new NonUniqueObjectException( id, persister.getEntityName() );
        }
        return new EntityIdentifierAndPersister(persister, id);
    }

    private static EntityIdentifierAndPersister getEntityIdentifierAndPersisterForExisting(EntityEntry entry, EventSource source) {
        if ( LOG.isTraceEnabled() ) {
            LOG.tracev(
                    "Refreshing ",
                    infoString( entry.getPersister(), entry.getId(), source.getFactory() )
            );
        }
        if ( !entry.isExistsInDatabase() ) {
            throw new UnresolvableObjectException(
                    entry.getId(),
                    "this instance does not yet exist as a row in the database"
            );
        }
        EntityPersister persister = entry.getPersister();
        Object id = entry.getId();
        return new EntityIdentifierAndPersister(persister, id);
    }

    private static void evictEntity(Object object, EntityPersister persister, Object id, EventSource source) {
        if ( persister.canWriteToCache() ) {
            Object previousVersion = null;
            if ( persister.isVersionPropertyGenerated() ) {
                // we need to grab the version value from the entity, otherwise
                // we have issues with generated-version entities that may have
                // multiple actions queued during the same flush
                previousVersion = persister.getVersion( object );
            }
            final EntityDataAccess cache = persister.getCacheAccessStrategy();
            final Object ck = cache.generateCacheKey(
                    id,
                    persister,
                    source.getFactory(),
                    source.getTenantIdentifier()
            );
            final SoftLock lock = cache.lockItem( source, ck, previousVersion );
            cache.remove( source, ck );
            source.getActionQueue().registerProcess( (success, session) -> cache.unlockItem( session, ck, lock ) );
        }
    }

    private static Object doRefresh(
            RefreshEvent event,
            EventSource source,
            Object object,
            EntityEntry entry,
            EntityPersister persister,
            LazyInitializer lazyInitializer,
            Object id,
            PersistenceContext persistenceContext) {
        // Handle the requested lock-mode (if one) in relation to the entry's (if one) current lock-mode
        LockOptions lockOptionsToUse = event.getLockOptions();
        final LockMode postRefreshLockMode = determinePostRefreshLockMode(entry, event, lockOptionsToUse);
        if ( entry != null ) {
            final LockMode currentLockMode = entry.getLockMode();
            if ( currentLockMode.greaterThan( lockOptionsToUse.getLockMode() ) ) {
                lockOptionsToUse = adjustLockOptions(event, currentLockMode, lockOptionsToUse);
            }
        }

        final Object result = persister.load( id, object, lockOptionsToUse, source );
        if ( result != null ) {
            // apply `postRefreshLockMode`, if needed
            if ( postRefreshLockMode != null ) {
                // if we get here, there was a previous entry, and we need to re-set its lock-mode
                //		- however, the refresh operation actually creates a new entry, so get it
                persistenceContext.getEntry( result ).setLockMode( postRefreshLockMode );
            }

            source.setReadOnly( result, isReadOnly( entry, persister, lazyInitializer, source ) );
        }
        return result;
    }

    private static LockMode determinePostRefreshLockMode(EntityEntry entry, RefreshEvent event, LockOptions lockOptionsToUse) {
        final LockMode requestedLockMode = lockOptionsToUse.getLockMode();
        if ( entry != null ) {
            final LockMode currentLockMode = entry.getLockMode();
            if ( currentLockMode.greaterThan( requestedLockMode ) ) {
                if ( currentLockMode == LockMode.WRITE
                        || currentLockMode == LockMode.PESSIMISTIC_WRITE
                        || currentLockMode == LockMode.PESSIMISTIC_READ ) {
                    return currentLockMode;
                }
            }
        }
        return null;
    }

    private static LockOptions adjustLockOptions(RefreshEvent event, LockMode currentLockMode, LockOptions lockOptionsToUse) {
        LockOptions adjusted = event.getLockOptions().makeCopy();
        if ( currentLockMode == LockMode.WRITE
                || currentLockMode == LockMode.PESSIMISTIC_WRITE
                || currentLockMode == LockMode.PESSIMISTIC_READ ) {
            adjusted.setLockMode( LockMode.READ );
        }
        else {
            adjusted.setLockMode( currentLockMode );
        }
        return adjusted;
    }

    private static boolean isReadOnly(
            EntityEntry entry,
            EntityPersister persister,
            LazyInitializer lazyInitializer,
            EventSource source) {
        // Keep the same read-only/modifiable setting for the entity that it had before refreshing;
        // If it was transient, then set it to the default for the source.
        if ( !persister.isMutable() ) {
            return true;
        }
        else if ( entry != null ) {
            return entry.isReadOnly();
        }
        else if ( lazyInitializer != null ) {
            return lazyInitializer.isReadOnly();
        }
        else {
            return source.isDefaultReadOnly();
        }
    }

    private static void evictCachedCollections(EntityPersister persister, Object id, EventSource source) {
        evictCachedCollections( persister.getPropertyTypes(), id, source );
    }

    private static void evictCachedCollections(Type[] types, Object id, EventSource source)
            throws HibernateException {
        final ActionQueue actionQueue = source.getActionQueue();
        final SessionFactoryImplementor factory = source.getFactory();
        final MappingMetamodelImplementor metamodel = factory.getRuntimeMetamodels().getMappingMetamodel();
        for ( Type type : types ) {
            if ( type.isCollectionType() ) {
                evictCollectionCache( (CollectionType) type, id, source, actionQueue, metamodel );
            }
            else if ( type.isComponentType() ) {
                final CompositeType compositeType = (CompositeType) type;
                evictCachedCollections( compositeType.getSubtypes(), id, source );
            }
        }
    }

    private static void evictCollectionCache(CollectionType type, Object id, EventSource source, ActionQueue actionQueue, MappingMetamodelImplementor metamodel) {
        final String role = type.getRole();
        final CollectionPersister collectionPersister = metamodel.getCollectionDescriptor( role );
        if ( collectionPersister.hasCache() ) {
            final CollectionDataAccess cache = collectionPersister.getCacheAccessStrategy();
            final Object ck = cache.generateCacheKey(
                    id,
                    collectionPersister,
                    source.getFactory(),
                    source.getTenantIdentifier()
            );
            final SoftLock lock = cache.lockItem( source, ck, null );
            cache.remove( source, ck );
            actionQueue.registerProcess( (success, session) -> cache.unlockItem( session, ck, lock ) );
        }
    }
}