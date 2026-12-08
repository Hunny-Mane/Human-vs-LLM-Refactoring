// Task: Review the Java code below and refactor any code smells while preserving behavior.
package org.hibernate.search.mapper.pojo.mapping.definition.programmatic.impl;

import org.hibernate.search.engine.backend.types.Projectable;
import org.hibernate.search.engine.backend.types.Searchable;
import org.hibernate.search.mapper.pojo.bridge.binding.spi.FieldModelContributorContext;
import org.hibernate.search.mapper.pojo.extractor.mapping.programmatic.ContainerExtractorPath;
import org.hibernate.search.mapper.pojo.mapping.building.spi.PojoPropertyMetadataContributor;
import org.hibernate.search.mapper.pojo.mapping.definition.programmatic.PropertyMappingStep;
import org.hibernate.search.mapper.pojo.mapping.definition.programmatic.PropertyMappingFieldStep;

class PropertyMappingFieldStepImpl extends AbstractPropertyMappingFieldOptionsStep<PropertyMappingFieldStepImpl>
        implements PropertyMappingFieldStep, PojoPropertyMetadataContributor {

    PropertyMappingFieldStepImpl(PropertyMappingStep parent, String relativeFieldName) {
        super( parent, relativeFieldName, FieldModelContributorContext::fieldTypeOptionsStep  );
        extractors( ContainerExtractorPath.noExtractors() );
    }

    @Override
    public PropertyMappingFieldStep projectable(Projectable projectable) {
        fieldModelContributor.add( c -> c.fieldTypeOptionsStep().projectable( projectable ) );
        return this;
    }

    @Override
    public PropertyMappingFieldStep searchable(Searchable searchable) {
        return this;
    }

    @Override
    public PropertyMappingFieldStep indexNullAs(String indexNullAs) {
        fieldModelContributor.add( c -> c.indexNullAs( indexNullAs ) );
        return this;
    }

}

// Refactored Java code: