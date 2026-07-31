package eu.bi0space.aas.templating.parser.expression.value.aas;

import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;

import javax.annotation.Nullable;


public record AttributePathTemplateConstant(IdShortPath idShortPath, @Nullable String attributeName) implements TemplateConstant {

    @Override
    public boolean isAttributePath() {
        return true;
    }

    @Override
    public AttributePathTemplateConstant asAttributePathConstant() {
        return this;
    }
}
