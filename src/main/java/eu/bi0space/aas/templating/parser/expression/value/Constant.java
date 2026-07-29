package eu.bi0space.aas.templating.parser.expression.value;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.TemplateExpression;


public interface Constant extends TemplateExpression, Value {
    @Override
    default Constant evaluate(EvaluationContext context) {
        return this;
    }
}
