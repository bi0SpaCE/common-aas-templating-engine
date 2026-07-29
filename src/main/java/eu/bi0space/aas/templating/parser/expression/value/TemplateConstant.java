package eu.bi0space.aas.templating.parser.expression.value;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.TemplateExpression;


public interface TemplateConstant extends TemplateExpression, Value {
    @Override
    default TemplateConstant evaluate(EvaluationContext context) {
        return this;
    }
}
