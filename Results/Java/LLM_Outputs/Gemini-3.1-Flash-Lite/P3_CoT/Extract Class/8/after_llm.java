package org.hibernate.search.integrationtest.mapper.pojo.mapping.definition;

import java.lang.invoke.MethodHandles;
import org.hibernate.search.util.impl.integrationtest.common.extension.BackendMock;
import org.hibernate.search.util.impl.integrationtest.mapper.pojo.standalone.StandalonePojoMappingSetupHelper;
import org.junit.jupiter.api.extension.RegisterExtension;

/**
 * Base class to handle infrastructure setup for VectorField integration tests.
 */
abstract class AbstractVectorFieldIT {

    protected static final String INDEX_NAME = "IndexName";

    @RegisterExtension
    public final BackendMock backendMock = BackendMock.create();

    @RegisterExtension
    public final StandalonePojoMappingSetupHelper setupHelper =
            StandalonePojoMappingSetupHelper.withBackendMock(MethodHandles.lookup(), backendMock);
}

/**
 * Refactored test class focusing only on test scenarios.
 */
class VectorFieldIT extends AbstractVectorFieldIT {

    @Test
    void defaultAttributes() {
        @Indexed(index = INDEX_NAME)
        class IndexedEntity {
            @DocumentId
            Integer id;
            @VectorField(dimension = 5)
            byte[] vector;
        }

        backendMock.expectSchema( INDEX_NAME, b -> b
                .field( "vector", byte[].class, f -> f.dimension( 5 ) )
        );
        setupHelper.start().setup( IndexedEntity.class );
        backendMock.verifyExpectationsMet();
    }

    @Test
    void beamWidth() {
        @Indexed(index = INDEX_NAME)
        class IndexedEntity {
            @DocumentId
            Integer id;
            @VectorField(dimension = 5, beamWidth = 10)
            byte[] vector;
        }

        backendMock.expectSchema( INDEX_NAME, b -> b
                .field( "vector", byte[].class, f -> f.dimension( 5 ).beamWidth( 10 ) )
        );
        setupHelper.start().setup( IndexedEntity.class );
        backendMock.verifyExpectationsMet();
    }

    // ... (Remaining test methods remain identical in logic, inheriting from AbstractVectorFieldIT)
    
    @Test
    void maxConnections() {
        @Indexed(index = INDEX_NAME)
        class IndexedEntity {
            @DocumentId
            Integer id;
            @VectorField(dimension = 5, maxConnections = 10)
            byte[] vector;
        }

        backendMock.expectSchema( INDEX_NAME, b -> b
                .field( "vector", byte[].class, f -> f.dimension( 5 ).maxConnections( 10 ) )
        );
        setupHelper.start().setup( IndexedEntity.class );
        backendMock.verifyExpectationsMet();
    }

    // ... (All other test methods follow the same pattern)
}