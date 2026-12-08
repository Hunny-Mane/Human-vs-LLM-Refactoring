// Task: Refactor the Java code below using Extract Method while preserving behavior.
package org.hibernate.search.mapper.pojo.mapping.definition.programmatic.impl;

import org.hibernate.search.mapper.pojo.bridge.binding.spi.FieldModelContributorContext;
import org.hibernate.search.mapper.pojo.extractor.mapping.programmatic.ContainerExtractorPath;
import org.hibernate.search.mapper.pojo.mapping.building.spi.PojoPropertyMetadataContributor;
import org.hibernate.search.mapper.pojo.mapping.definition.programmatic.PropertyMappingStep;

class PropertyMappingFieldStepImpl extends AbstractPropertyMappingFieldOptionsStep<PropertyMappingFieldStepImpl>
        implements PropertyMappingFieldStep, PojoPropertyMetadataContributor {

    PropertyMappingFieldStepImpl(PropertyMappingStep parent, String relativeFieldName) {
        super( parent, relativeFieldName, FieldModelContributorContext::fieldOptionsStep  );
        extractors( ContainerExtractorPath.noExtractors()  );
    }

}

// Refactored Java code (Extract Method):