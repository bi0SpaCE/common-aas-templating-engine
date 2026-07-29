package eu.bi0space.aas.templating.parser.expression;

import eu.bi0space.aas.templating.parser.expression.value.Constant;


public interface TemplateExpression {
    Constant evaluate(EvaluationContext context);


    default void addParameter(TemplateExpression parameter) {
        throw new UnsupportedOperationException("%s does not allow adding parameters");
    }

}
