package eu.bi0space.aas.templating.parser.expression.value;

import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;
import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.parser.expression.value.aas.AttributePathValue;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;

import javax.management.Attribute;


public record StringValue(String value) implements Value {
    @Override
    public boolean isString() {
        return true;
    }


    @Override
    public String asString() {
        return value;
    }

    @Override
    public AttributePathValue asAttributePathConstant() {
        return new AttributePathValue(IdShortPath.parse(value), null);
    }

    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
