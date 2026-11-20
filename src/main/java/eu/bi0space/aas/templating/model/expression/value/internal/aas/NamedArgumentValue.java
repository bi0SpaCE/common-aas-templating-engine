package eu.bi0space.aas.templating.model.expression.value.internal.aas;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.model.expression.value.Value;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;


public record NamedArgumentValue(String string, Value constant) implements Value {
    @Override
    public boolean isNamedArgument() {
        return true;
    }


    @Override
    public NamedArgumentValue asNamedArgumentValue() {
        return this;
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
