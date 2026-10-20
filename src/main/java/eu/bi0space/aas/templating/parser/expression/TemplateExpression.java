package eu.bi0space.aas.templating.parser.expression;

import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.parser.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.parser.expression.value.Value;


public interface TemplateExpression {
    Value evaluate(EvaluationContext context) throws EnvironmentCommunicationException;


    default void addParameter(TemplateExpression parameter) {
        throw new UnsupportedOperationException(String.format("%s does not allow adding parameters", this.getClass().getSimpleName()));
    }

}
