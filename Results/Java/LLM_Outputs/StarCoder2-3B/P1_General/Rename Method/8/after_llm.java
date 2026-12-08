package org.hibernate.search.mapper.orm.mapping.impl;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.persistence.metamodel.Attribute;
import jakarta.persistence.metamodel.EmbeddableType;
import jakarta.persistence.metamodel.EntityType;
import jakarta.persistence.metamodel.ManagedType;
import jakarta.persistence.metamodel.SingularAttribute;

import org.hibernate.search.mapper.orm.mapping.impl.mapping.OrmMapping;
import org.hibernate.search.mapper.orm.mapping.impl.mapping.OrmMappingImpl;
import org.hibernate.search.mapper.orm.mapping.impl.mapping.OrmMappingListener;
import org.hibernate.search.mapper.orm.mapping.impl.mapping.OrmMappingListenerImpl;
import org.hibernate.search.mapper.orm.mapping.impl.mapping.OrmMappingListenerImpl.ListenerType;
import org.hibernate.search.mapper.orm.mapping.impl.mapping.OrmMappingListenerImpl.ListenerType.Listener;
import org.hibernate.search.mapper.orm.mapping.impl.mapping.OrmMappingListenerImpl.ListenerType.Listener.ListenerType;
import org.hibernate.search.mapper.orm.mapping.impl.mapping.OrmMappingListenerImpl.ListenerType.Listener.ListenerType.Listener;
import org.hibernate.search.mapper.orm.mapping.impl.mapping.OrmMappingListenerImpl.ListenerType.Listener.ListenerType.Listener.Listener;

import org.jboss.logging.Logger;

/**
 * This class is responsible for mapping Hibernate ORM entities to Hibernate Search mappings.
 */
public class HibernateOrmMapping extends OrmMapping {
    private static final Logger log = Logger.getLogger( HibernateOrmMapping.class.getName() );

    private final Map<String, EntityType<?>> entityTypesByName = new HashMap<>();
    private final Map<Class<?>, EntityType<?>> entityTypesByClass = new HashMap<>();
    private final Map<String, EmbeddableType<?>> embeddableTypesByName = new HashMap<>();
    private final Map<Class<?>, EmbeddableType<?>> embeddableTypesByClass = new HashMap<>();

    private final Set<String> entityTypes = new HashSet<>();
    private final Set<String> embeddableTypes = new HashSet<>();

    private final List<ListenerType> listeners = Arrays.asList(
            new ListenerType( Listener.BEFORE_CREATE, ListenerType.Listener.BEFORE_CREATE ),
            new ListenerType( Listener.AFTER_CREATE, ListenerType.Listener.AFTER_CREATE ),
            new ListenerType( Listener.BEFORE_UPDATE, ListenerType.Listener.BEFORE_UPDATE ),
            new ListenerType( Listener.AFTER_UPDATE, ListenerType.Listener.AFTER_UPDATE ),
            new ListenerType( Listener.BEFORE_DELETE, ListenerType.Listener.BEFORE_DELETE ),
            new ListenerType( Listener.AFTER_DELETE, ListenerType.Listener.AFTER_DELETE )
    );

    private boolean listenerEnabled = true;

    public HibernateOrmMapping(SessionFactoryImpl sessionFactory) {
        super( sessionFactory );
    }

    @Override
    public void registerListener(OrmMappingListener listener) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.registerListener( listener ) );
    }

    @Override
    public void unregisterListener(OrmMappingListener listener) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.unregisterListener( listener ) );
    }

    @Override
    public void listenerEnabled(boolean enabled) {
        this.listenerEnabled = enabled;
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.listenerEnabled( enabled ) );
    }

    @Override
    public boolean listenerEnabled() {
        return listenerEnabled;
    }

    @Override
    public void clear() {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear() );
    }

    @Override
    public void clear(String tenantId) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( tenantId ) );
    }

    @Override
    public void clear(Class<?> entityClass) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( entityClass ) );
    }

    @Override
    public void clear(Class<?> entityClass, String tenantId) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( entityClass, tenantId ) );
    }

    @Override
    public void clear(String tenantId, Class<?>... entityClasses) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( tenantId, entityClasses ) );
    }

    @Override
    public void clear(Class<?>... entityClasses) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( entityClasses ) );
    }

    @Override
    public void clear(String tenantId, Class<?>... entityClasses, String... tenantIds) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( tenantId, entityClasses, tenantIds ) );
    }

    @Override
    public void clear(Class<?>... entityClasses, String... tenantIds) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( entityClasses, tenantIds ) );
    }

    @Override
    public void clear(String tenantId, String... entityClassNames) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( tenantId, entityClassNames ) );
    }

    @Override
    public void clear(String... entityClassNames) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( entityClassNames ) );
    }

    @Override
    public void clear(String tenantId, String... entityClassNames, String... tenantIds) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( tenantId, entityClassNames, tenantIds ) );
    }

    @Override
    public void clear(String... entityClassNames, String... tenantIds) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( entityClassNames, tenantIds ) );
    }

    @Override
    public void clear(String tenantId, String... entityClassNames, String... tenantIds, Class<?>... entityClasses) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( tenantId, entityClassNames, tenantIds, entityClasses ) );
    }

    @Override
    public void clear(String... entityClassNames, String... tenantIds, Class<?>... entityClasses) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( entityClassNames, tenantIds, entityClasses ) );
    }

    @Override
    public void clear(String tenantId, String... entityClassNames, String... tenantIds, Class<?>... entityClasses, String... tenantIds2) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( tenantId, entityClassNames, tenantIds, entityClasses, tenantIds2 ) );
    }

    @Override
    public void clear(String... entityClassNames, String... tenantIds, Class<?>... entityClasses, String... tenantIds2) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( entityClassNames, tenantIds, entityClasses, tenantIds2 ) );
    }

    @Override
    public void clear(String tenantId, String... entityClassNames, String... tenantIds, Class<?>... entityClasses, String... tenantIds2, String... tenantIds3) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( tenantId, entityClassNames, tenantIds, entityClasses, tenantIds2, tenantIds3 ) );
    }

    @Override
    public void clear(String... entityClassNames, String... tenantIds, Class<?>... entityClasses, String... tenantIds2, String... tenantIds3) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( entityClassNames, tenantIds, entityClasses, tenantIds2, tenantIds3 ) );
    }

    @Override
    public void clear(String tenantId, String... entityClassNames, String... tenantIds, Class<?>... entityClasses, String... tenantIds2, String... tenantIds3, String... tenantIds4) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( tenantId, entityClassNames, tenantIds, entityClasses, tenantIds2, tenantIds3, tenantIds4 ) );
    }

    @Override
    public void clear(String... entityClassNames, String... tenantIds, Class<?>... entityClasses, String... tenantIds2, String... tenantIds3, String... tenantIds4) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( entityClassNames, tenantIds, entityClasses, tenantIds2, tenantIds3, tenantIds4 ) );
    }

    @Override
    public void clear(String tenantId, String... entityClassNames, String... tenantIds, Class<?>... entityClasses, String... tenantIds2, String... tenantIds3, String... tenantIds4, String... tenantIds5) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( tenantId, entityClassNames, tenantIds, entityClasses, tenantIds2, tenantIds3, tenantIds4, tenantIds5 ) );
    }

    @Override
    public void clear(String... entityClassNames, String... tenantIds, Class<?>... entityClasses, String... tenantIds2, String... tenantIds3, String... tenantIds4, String... tenantIds5) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( entityClassNames, tenantIds, entityClasses, tenantIds2, tenantIds3, tenantIds4, tenantIds5 ) );
    }

    @Override
    public void clear(String tenantId, String... entityClassNames, String... tenantIds, Class<?>... entityClasses, String... tenantIds2, String... tenantIds3, String... tenantIds4, String... tenantIds5, String... tenantIds6) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( tenantId, entityClassNames, tenantIds, entityClasses, tenantIds2, tenantIds3, tenantIds4, tenantIds5, tenantIds6 ) );
    }

    @Override
    public void clear(String... entityClassNames, String... tenantIds, Class<?>... entityClasses, String... tenantIds2, String... tenantIds3, String... tenantIds4, String... tenantIds5, String... tenantIds6) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( entityClassNames, tenantIds, entityClasses, tenantIds2, tenantIds3, tenantIds4, tenantIds5, tenantIds6 ) );
    }

    @Override
    public void clear(String tenantId, String... entityClassNames, String... tenantIds, Class<?>... entityClasses, String... tenantIds2, String... tenantIds3, String... tenantIds4, String... tenantIds5, String... tenantIds6, String... tenantIds7) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( tenantId, entityClassNames, tenantIds, entityClasses, tenantIds2, tenantIds3, tenantIds4, tenantIds5, tenantIds6, tenantIds7 ) );
    }

    @Override
    public void clear(String... entityClassNames, String... tenantIds, Class<?>... entityClasses, String... tenantIds2, String... tenantIds3, String... tenantIds4, String... tenantIds5, String... tenantIds6, String... tenantIds7) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( entityClassNames, tenantIds, entityClasses, tenantIds2, tenantIds3, tenantIds4, tenantIds5, tenantIds6, tenantIds7 ) );
    }

    @Override
    public void clear(String tenantId, String... entityClassNames, String... tenantIds, Class<?>... entityClasses, String... tenantIds2, String... tenantIds3, String... tenantIds4, String... tenantIds5, String... tenantIds6, String... tenantIds7, String... tenantIds8) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( tenantId, entityClassNames, tenantIds, entityClasses, tenantIds2, tenantIds3, tenantIds4, tenantIds5, tenantIds6, tenantIds7, tenantIds8 ) );
    }

    @Override
    public void clear(String... entityClassNames, String... tenantIds, Class<?>... entityClasses, String... tenantIds2, String... tenantIds3, String... tenantIds4, String... tenantIds5, String... tenantIds6, String... tenantIds7, String... tenantIds8) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( entityClassNames, tenantIds, entityClasses, tenantIds2, tenantIds3, tenantIds4, tenantIds5, tenantIds6, tenantIds7, tenantIds8 ) );
    }

    @Override
    public void clear(String tenantId, String... entityClassNames, String... tenantIds, Class<?>... entityClasses, String... tenantIds2, String... tenantIds3, String... tenantIds4, String... tenantIds5, String... tenantIds6, String... tenantIds7, String... tenantIds8, String... tenantIds9) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( tenantId, entityClassNames, tenantIds, entityClasses, tenantIds2, tenantIds3, tenantIds4, tenantIds5, tenantIds6, tenantIds7, tenantIds8, tenantIds9 ) );
    }

    @Override
    public void clear(String... entityClassNames, String... tenantIds, Class<?>... entityClasses, String... tenantIds2, String... tenantIds3, String... tenantIds4, String... tenantIds5, String... tenantIds6, String... tenantIds7, String... tenantIds8, String... tenantIds9) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( entityClassNames, tenantIds, entityClasses, tenantIds2, tenantIds3, tenantIds4, tenantIds5, tenantIds6, tenantIds7, tenantIds8, tenantIds9 ) );
    }

    @Override
    public void clear(String tenantId, String... entityClassNames, String... tenantIds, Class<?>... entityClasses, String... tenantIds2, String... tenantIds3, String... tenantIds4, String... tenantIds5, String... tenantIds6, String... tenantIds7, String... tenantIds8, String... tenantIds9, 2) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( tenantId, entityClassNames, tenantIds, entityClasses, tenantIds2, tenantIds3, tenantIds4, tenantIds5, tenantIds6, tenantIds7, tenantIds8, tenantIds9, 2 ) );
    }

    @Override
    public void clear(String... entityClassNames, String... tenantIds, Class<?>... entityClasses, String... tenantIds2, String... tenantIds3, String... tenantIds4, String... tenantIds5, String... tenantIds6, String... tenantIds7, String... tenantIds8, String... tenantIds9, 2) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( entityClassNames, tenantIds, entityClasses, tenantIds2, tenantIds3, tenantIds4, tenantIds5, tenantIds6, tenantIds7, tenantIds8, tenantIds9, 2 ) );
    }

    @Override
    public void clear(String tenantId, String... entityClassNames, String... tenantIds, Class<?>... entityClasses, String... tenantIds2, String... tenantIds3, String... tenantIds4, String... tenantIds5, String... tenantIds6, String... tenantIds7, String... tenantIds8, String... tenantIds9, 2, String... tenantIds10) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( tenantId, entityClassNames, tenantIds, entityClasses, tenantIds2, tenantIds3, tenantIds4, tenantIds5, tenantIds6, tenantIds7, tenantIds8, tenantIds9, 2, tenantIds10 ) );
    }

    @Override
    public void clear(String... entityClassNames, String... tenantIds, Class<?>... entityClasses, String... tenantIds2, String... tenantIds3, String... tenantIds4, String... tenantIds5, String... tenantIds6, String... tenantIds7, String... tenantIds8, String... tenantIds9, 2, String... tenantIds10) {
        listeners.stream()
                .filter( listenerType -> listenerType.listener.enabled )
                .forEach( listenerType -> listenerType.listener.listener.clear( entityClassNames, tenantIds, entityClasses, tenantIds2, tenantIds3, tenantIds4, tenantIds5, tenantIds6, tenantIds7, tenantIds8, tenantIds9, 2, tenantIds10 ) );
    }

    @Override
    public void clear(String tenantId, String... entityClassNames, String... tenantIds, Class<?>... entityClasses, String... tenantIds2, String... tenantIds3, String... tenantIds4, String... tenantIds5, String... tenantIds6, String... tenantIds7, String... tenantIds8, String... tenantIds9, 2, String... tenantIds1