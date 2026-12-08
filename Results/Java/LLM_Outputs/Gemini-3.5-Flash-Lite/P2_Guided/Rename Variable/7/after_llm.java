package org.hibernate.orm.test.mapping.type.java;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Types;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.hibernate.dialect.Dialect;
import org.hibernate.dialect.NationalizationSupport;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.metamodel.mapping.PluralAttributeMapping;
import org.hibernate.metamodel.mapping.internal.BasicAttributeMapping;
import org.hibernate.metamodel.mapping.internal.BasicValuedCollectionPart;
import org.hibernate.persister.entity.EntityPersister;
import org.hibernate.type.descriptor.jdbc.spi.JdbcTypeRegistry;

import org.hibernate.testing.orm.junit.DomainModel;
import org.hibernate.testing.orm.junit.JiraKey;
import org.hibernate.testing.orm.junit.SessionFactory;
import org.hibernate.testing.orm.junit.SessionFactoryScope;
import org.junit.jupiter.api.Test;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.Table;

@DomainModel(annotatedClasses = LocaleMappingTests.LocaleMappingTestEntity.class)
@SessionFactory
@JiraKey("HHH-17466")
public class LocaleMappingTests {

    @Test
    public void basicAssertions(SessionFactoryScope scope) {
        final SessionFactoryImplementor sessionFactoryImplementor = scope.getSessionFactory();
        final JdbcTypeRegistry jdbcTypeRegistry = sessionFactoryImplementor.getTypeConfiguration().getJdbcTypeRegistry();
        final EntityPersister entityPersister = sessionFactoryImplementor.getMappingMetamodel().getEntityDescriptor(
                LocaleMappingTestEntity.class );

        {
            final BasicAttributeMapping localeAttributeMapping = (BasicAttributeMapping) entityPersister.findAttributeMapping(
                    "locale" );
            assertThat( localeAttributeMapping.getJdbcMapping().getJdbcType() )
                    .isEqualTo( jdbcTypeRegistry.getDescriptor( Types.VARCHAR ) );
            assertThat( localeAttributeMapping.getJdbcMapping().getJavaTypeDescriptor().getJavaTypeClass() ).isEqualTo(
                    Locale.class );
        }

        {
            final PluralAttributeMapping localesAttributeMapping = (PluralAttributeMapping) entityPersister.findAttributeMapping(
                    "locales" );
            final BasicValuedCollectionPart basicValuedCollectionPart = (BasicValuedCollectionPart) localesAttributeMapping.getElementDescriptor();
            assertThat( basicValuedCollectionPart.getJdbcMapping().getJdbcType() )
                    .isEqualTo( jdbcTypeRegistry.getDescriptor( Types.VARCHAR ) );
            assertThat( basicValuedCollectionPart.getJdbcMapping().getJavaTypeDescriptor().getJavaTypeClass() ).isEqualTo(
                    Locale.class );
        }

        {
            final PluralAttributeMapping countByLocaleAttributeMapping = (PluralAttributeMapping) entityPersister.findAttributeMapping(
                    "countByLocale" );
            final BasicValuedCollectionPart basicValuedCollectionPartKey = (BasicValuedCollectionPart) countByLocaleAttributeMapping.getIndexDescriptor();
            assertThat( basicValuedCollectionPartKey.getJdbcMapping().getJdbcType() )
                    .isEqualTo( jdbcTypeRegistry.getDescriptor( Types.VARCHAR ) );
            assertThat( basicValuedCollectionPartKey.getJdbcMapping().getJavaTypeDescriptor().getJavaTypeClass() ).isEqualTo(
                    Locale.class );
        }
    }

    @Test
    public void testUsage(SessionFactoryScope scope) {
        final LocaleMappingTestEntity firstEntity = new LocaleMappingTestEntity( 1, Locale.ENGLISH, "Hello" );
        final LocaleMappingTestEntity secondEntity = new LocaleMappingTestEntity( 2, Locale.FRENCH, "Salut" );

        scope.inTransaction( (session) -> {
            session.save( firstEntity );
            session.save( secondEntity );
        } );

        try {
            scope.inTransaction( (session) -> assertThat( session.createQuery(
                            "from LocaleMappingTestEntity where locale = ?1",
                            LocaleMappingTestEntity.class
                    )
                    .setParameter( 1, Locale.FRENCH )
                    .list() )
                    .extracting( LocaleMappingTestEntity::getId )
                    .containsExactly( 2 ) );
        }
        finally {
            scope.inTransaction( session -> session.delete( firstEntity ) );
            scope.inTransaction( session -> session.delete( secondEntity ) );
        }
    }

    @Entity(name = "LocaleMappingTestEntity")
    @Table(name = "locale_map_test_entity")
    public static class LocaleMappingTestEntity {
        private Integer identifier;
        private Locale localeValue;
        private String entityName;

        private Set<Locale> localeSet = new HashSet<>();
        private Map<Locale, Integer> localeCountMap = new HashMap<>();

        public LocaleMappingTestEntity() {
        }

        public LocaleMappingTestEntity(Integer identifier, Locale localeValue, String entityName) {
            this.identifier = identifier;
            this.localeValue = localeValue;
            this.entityName = entityName;
        }

        @Id
        public Integer getId() {
            return identifier;
        }

        public void setId(Integer identifier) {
            this.identifier = identifier;
        }

        public String getName() {
            return entityName;
        }

        public void setName(String entityName) {
            this.entityName = entityName;
        }

        public Locale getLocale() {
            return localeValue;
        }

        public void setLocale(Locale localeValue) {
            this.localeValue = localeValue;
        }

        @ElementCollection
        @CollectionTable(
                name = "entity_locale",
                joinColumns = @JoinColumn(name = "entity_id")
        )
        @Column(name = "locales")
        public Set<Locale> getLocales() {
            return localeSet;
        }

        public void setLocales(Set<Locale> localeSet) {
            this.localeSet = localeSet;
        }

        @ElementCollection
        @CollectionTable(name = "count_by_locale", joinColumns = @JoinColumn(name = "entity_id"))
        @MapKeyColumn(name = "locl")
        @Column(name = "cnt")
        public Map<Locale, Integer> getCountByLocale() {
            return localeCountMap;
        }

        public void setCountByLocale(Map<Locale, Integer> localeCountMap) {
            this.localeCountMap = localeCountMap;
        }
    }
}