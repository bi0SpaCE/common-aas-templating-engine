package eu.bi0space.aas.templating.parser.expression.value;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;


/**
 * Value to be returned if the type of the value is yet to be resolved.
 *
 * @param value A value with a type to be resolved.
 */
public record OtherValue(Object value) implements Value {
    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
