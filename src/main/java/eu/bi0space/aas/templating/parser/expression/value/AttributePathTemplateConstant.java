package eu.bi0space.aas.templating.parser.expression.value;

import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;


public record AttributePathTemplateConstant(IdShortPath idShortPath, String attributeName) implements TemplateConstant {

    public boolean isAttributePathConstant() {
        return true;
    }


    public AttributePathTemplateConstant asAttributePathConstant() {
        return this;
    }
}
