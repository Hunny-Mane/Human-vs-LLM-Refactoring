package org.hibernate.search.mapper.pojo.mapping.definition.programmatic.impl;

import org.hibernate.search.engine.backend.types.Projectable;
import org.hibernate.search.engine.backend.types.Searchable;
import org.hibernate.search.engine.backend.types.VectorSimilarity;
import org.hibernate.search.mapper.pojo.bridge.binding.spi.FieldModelContributorContext;
import org.hibernate.search.mapper.pojo.extractor.mapping.programmatic.ContainerExtractorPath;
import org.hibernate.search.mapper.pojo.mapping.building.spi.PojoPropertyMetadataContributor;
import org.hibernate.search.mapper.pojo.mapping.definition.programmatic.PropertyMappingStep;
import org.hibernate.search.mapper.pojo.mapping.definition.programmatic.PropertyMappingVectorFieldStep;

import java.util.function.Consumer;

class PropertyMappingVectorFieldStepImpl extends AbstractPropertyMappingFieldOptionsStep<PropertyMappingVectorFieldStepImpl>
        implements PropertyMappingVectorFieldStep, PojoPropertyMetadataContributor {

    PropertyMappingVectorFieldStepImpl(PropertyMappingStep parent, int dimension, String relativeFieldName) {
        super( parent, relativeFieldName, FieldModelContributorContext::vectorTypeOptionsStep );
        extractors( ContainerExtractorPath.noExtractors() );
    }

    @Override
    public PropertyMappingVectorFieldStep projectable(Projectable projectable) {
        addVectorFieldContributor(c -> c.projectable(projectable));
        return this;
    }

    @Override
    public PropertyMappingVectorFieldStep searchable(Searchable searchable) {
        return this;
    }

    @Override
    public PropertyMappingVectorFieldStep vectorSimilarity(VectorSimilarity vectorSimilarity) {
        addVectorFieldContributor(c -> c.vectorSimilarity(vectorSimilarity));
        return this;
    }

    @Override
    public PropertyMappingVectorFieldStep beamWidth(int beamWidth) {
        addVectorFieldContributor(c -> c.beamWidth(beamWidth));
        return this;
    }

    @Override
    public PropertyMappingVectorFieldStep maxConnections(int maxConnections) {
        addVectorFieldContributor(c -> c.maxConnections(maxConnections));
        return this;
    }

    @Override
    public PropertyMappingVectorFieldStep indexNullAs(String indexNullAs) {
        fieldModelContributor.add( c -> c.indexNullAs( indexNullAs ) );
        return this;
    }

    private void addVectorFieldContributor(Consumer<org.hibernate.search.mapper.pojo.bridge.binding.spi.VectorFieldTypeOptionsStep<?>> contributor) {
        fieldModelContributor.add(c -> contributor.accept(c.vectorTypeOptionsStep()));
    }

}