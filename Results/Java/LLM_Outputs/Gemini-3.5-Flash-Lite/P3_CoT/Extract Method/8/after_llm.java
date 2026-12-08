package org.hibernate.search.mapper.pojo.mapping.definition.programmatic.impl;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

import org.hibernate.search.engine.backend.types.Projectable;
import org.hibernate.search.engine.backend.types.Searchable;
import org.hibernate.search.engine.backend.types.VectorSimilarity;
import org.hibernate.search.mapper.pojo.bridge.binding.spi.FieldModelContributorContext;
import org.hibernate.search.mapper.pojo.extractor.mapping.programmatic.ContainerExtractorPath;
import org.hibernate.search.mapper.pojo.mapping.building.spi.PojoPropertyMetadataContributor;
import org.hibernate.search.mapper.pojo.mapping.definition.programmatic.PropertyMappingStep;
import org.hibernate.search.mapper.pojo.mapping.definition.programmatic.PropertyMappingVectorFieldStep;

class PropertyMappingVectorFieldStepImpl extends AbstractPropertyMappingFieldOptionsStep<PropertyMappingVectorFieldStepImpl>
        implements PropertyMappingVectorFieldStep, PojoPropertyMetadataContributor {

    PropertyMappingVectorFieldStepImpl(PropertyMappingStep parent, int dimension, String relativeFieldName) {
        super( parent, relativeFieldName, FieldModelContributorContext::vectorTypeOptionsStep );
        extractors( ContainerExtractorPath.noExtractors() );
    }

    @Override
    public PropertyMappingVectorFieldStep projectable(Projectable projectable) {
        return configureVectorOption( options -> options.projectable( projectable ) );
    }

    @Override
    public PropertyMappingVectorFieldStep searchable(Searchable searchable) {
        return this;
    }

    @Override
    public PropertyMappingVectorFieldStep vectorSimilarity(VectorSimilarity vectorSimilarity) {
        return configureVectorOption( options -> options.vectorSimilarity( vectorSimilarity ) );
    }

    @Override
    public PropertyMappingVectorFieldStep beamWidth(int beamWidth) {
        return configureVectorOption( options -> options.beamWidth( beamWidth ) );
    }

    @Override
    public PropertyMappingVectorFieldStep maxConnections(int maxConnections) {
        return configureVectorOption( options -> options.maxConnections( maxConnections ) );
    }

    @Override
    public PropertyMappingVectorFieldStep indexNullAs(String indexNullAs) {
        fieldModelContributor.add( c -> c.indexNullAs( indexNullAs ) );
        return this;
    }

    /**
     * Extracts the repetitive logic of adding a vector type option to the field model contributor.
     */
    private PropertyMappingVectorFieldStep configureVectorOption(
            Consumer<org.hibernate.search.engine.backend.types.dsl.VectorFieldTypeOptionsStep<?>> optionConfigurer) {
        fieldModelContributor.add( c -> optionConfigurer.accept( c.vectorTypeOptionsStep() ) );
        return this;
    }

}