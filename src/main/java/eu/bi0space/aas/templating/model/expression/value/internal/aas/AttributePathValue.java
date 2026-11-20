package eu.bi0space.aas.templating.model.expression.value.internal.aas;

import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;
import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.model.expression.value.Value;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;

import javax.annotation.Nullable;


public record AttributePathValue(IdShortPath idShortPath, @Nullable String attributeName) implements Value {

    @Override
    public boolean isAttributePath() {
        return true;
    }


    @Override
    public AttributePathValue asAttributePathConstant() {
        return this;
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
