package org.hibernate.id.insert;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Collectors;

import org.hibernate.dialect.Dialect;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.generator.EventType;
import org.hibernate.generator.values.GeneratedValueBasicResultBuilder;
import org.hibernate.id.PostInsertIdentityPersister;
import org.hibernate.jdbc.Expectation;
import org.hibernate.metamodel.mapping.EntityRowIdMapping;
import org.hibernate.persister.entity.EntityPersister;
import org.hibernate.sql.model.ast.builder.TableInsertBuilderStandard;
import org.hibernate.sql.model.ast.builder.TableMutationBuilder;
import org.hibernate.type.Type;

import static org.hibernate.generator.values.internal.GeneratedValuesHelper.getActualGeneratedModelPart;

/**
 * Uses a unique key of the inserted entity to locate the newly inserted row.
 *
 * @author Gavin King
 */
public class UniqueKeySelectingDelegate extends AbstractSelectingDelegate {
    private final String[] uniqueKeyPropertyNames;
    private final Type[] uniqueKeyTypes;

    private final String idSelectString;

    /**
     * @deprecated Use {@link #UniqueKeySelectingDelegate(EntityPersister, String[], EventType)} instead.
     */
    @Deprecated( forRemoval = true, since = "6.5" )
    public UniqueKeySelectingDelegate(PostInsertIdentityPersister persister, Dialect dialect, String[] uniqueKeyPropertyNames) {
        this( persister, uniqueKeyPropertyNames, EventType.INSERT );
    }

    public UniqueKeySelectingDelegate(
            EntityPersister persister,
            String[] uniqueKeyPropertyNames,
            EventType timing) {
        super( persister, timing, true, true );

        this.uniqueKeyPropertyNames = uniqueKeyPropertyNames;

        this.uniqueKeyTypes = new Type[ uniqueKeyPropertyNames.length ];
        for ( int i = 0; i < uniqueKeyPropertyNames.length; i++ ) {
            uniqueKeyTypes[i] = persister.getPropertyType( uniqueKeyPropertyNames[i] );
        }

        final EntityRowIdMapping rowIdMapping = persister.getRowIdMapping();
        if ( !persister.isIdentifierAssignedByInsert()
                || persister.getInsertGeneratedProperties().size() > 1
                || rowIdMapping != null ) {
            final List<GeneratedValueBasicResultBuilder> resultBuilders = jdbcValuesMappingProducer.getResultBuilders();
            final String[] columnNames = resultBuilders.stream()
                    .map( builder -> getActualGeneratedModelPart( builder.getModelPart() ).getSelectionExpression() )
                    .toArray( String[]::new );
            
            idSelectString = persister.getSelectByUniqueKeyString( uniqueKeyPropertyNames, columnNames );
        }
        else {
            idSelectString = persister.getSelectByUniqueKeyString( uniqueKeyPropertyNames );
        }
    }

    protected String getSelectSQL() {
        return idSelectString;
    }

    @Override
    public TableMutationBuilder<?> createTableMutationBuilder(
            Expectation expectation,
            SessionFactoryImplementor factory) {
        return new TableInsertBuilderStandard( persister, persister.getIdentifierTableMapping(), factory );
    }

    protected void bindParameters(Object entity, PreparedStatement ps, SharedSessionContractImplementor session)
            throws SQLException {
        int index = 1;
        for ( int i = 0; i < uniqueKeyPropertyNames.length; i++ ) {
            final Type type = uniqueKeyTypes[i];
            type.nullSafeSet( ps, persister.getPropertyValue( entity, uniqueKeyPropertyNames[i] ), index, session );
            index += type.getColumnSpan( session.getFactory() );
        }
    }
}