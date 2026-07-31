package eu.bi0space.aas.templating.parser.expression;

import eu.bi0space.aas.templating.parser.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;


public interface TemplateExpression {
    TemplateConstant evaluate(EvaluationContext context);


    default void addParameter(TemplateExpression parameter) {
        throw new UnsupportedOperationException(String.format("%s does not allow adding parameters", this.getClass().getSimpleName()));
    }

}
