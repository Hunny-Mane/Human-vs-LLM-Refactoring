package org.hibernate.search.mapper.pojo.mapping.definition.programmatic.impl;

import org.hibernate.search.mapper.pojo.extractor.mapping.programmatic.ContainerExtractorPath;
import org.hibernate.search.mapper.pojo.mapping.building.spi.PojoPropertyMetadataContributor;
import org.hibernate.search.mapper.pojo.mapping.definition.programmatic.PropertyMappingStep;

class PropertyMappingStepImpl extends AbstractPropertyMappingFieldOptionsStep<PropertyMappingStepImpl>
        implements PropertyMappingStep, PojoPropertyMetadataContributor {

    PropertyMappingStepImpl(PropertyMappingStep parent, String relativeFieldName) {
        super( parent, relativeFieldName, FieldModelContributorContext::fieldOptionsStep  );
        extractors( ContainerExtractorPath.noExtractors()  );
    }

}
package org.hibernate.search.mapper.pojo.mapping.definition.programmatic.impl;

import org.hibernate.search.mapper.pojo.extractor.mapping.programmatic.ContainerExtractorPath;
import org.hibernate.search.mapper.pojo.mapping.building.spi.PojoPropertyMetadataContributor;
import org.hibernate.search.mapper.pojo.mapping.definition.programmatic.PropertyMappingStep;

class PropertyMappingStepImpl extends AbstractPropertyMappingFieldOptionsStep<PropertyMappingStepImpl>
        implements PropertyMappingStep, PojoPropertyMetadataContributor {

    PropertyMappingStepImpl(PropertyMappingStep parent, String relativeFieldName) {
        super( parent, relativeFieldName, FieldModelContributorContext::fieldOptionsStep  );
        extractors( ContainerExtractorPath.noExtractors()  );
    }

}
package org.hibernate.search.mapper.pojo.mapping.definition.programmatic.impl;

import org.hibernate.search.mapper.pojo.extractor.mapping.programmatic.ContainerExtractorPath;
import org.hibernate.search.mapper.pojo.mapping.building.spi.PojoPropertyMetadataContributor;
import org.hibernate.search.mapper.pojo.mapping.definition.programmatic.PropertyMappingStep;

class PropertyMappingStepImpl extends AbstractPropertyMappingFieldOptionsStep<PropertyMappingStepImpl>
        implements PropertyMappingStep, PojoPropertyMetadataContributor {

    PropertyMappingStepImpl(PropertyMappingStep parent, String relativeFieldName) {
        super( parent, relativeFieldName, FieldModelContributorContext::fieldOptionsStep  );
        extractors( ContainerExtractorPath.noExtractors()  );
    }

}