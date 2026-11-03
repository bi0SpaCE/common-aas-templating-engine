package eu.bi0space.aas.templating.parser.expression;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;


public interface TemplateExpression {
    <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException;

    default void addParameter(TemplateExpression parameter) {
        throw new UnsupportedOperationException(String.format("%s does not allow adding parameters", this.getClass().getSimpleName()));
    }

}
