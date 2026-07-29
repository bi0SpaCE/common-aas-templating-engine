package eu.bi0space.aas.templating.parser.expression.function;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.TemplateExpression;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;


public class TernaryFunction extends Function {

    public TemplateConstant evaluate(EvaluationContext context) {
        if (getParameters().isEmpty()) {
            throw new IllegalArgumentException("Function called without parameters");
        }
        if (getParameters().size() == 1) {
            // No actual ternary, simply evaluate the parameter.
            return getCondition().evaluate(context);
        }
        else if (getParameters().size() == 3) {
            TemplateConstant conditionResult = getCondition().evaluate(context);
            if (conditionResult.isBoolean() && conditionResult.asBooleanConstant().value().equals(Boolean.TRUE)) {
                return getFirstOption().evaluate(context);
            }
            else if (conditionResult.isBoolean() && conditionResult.asBooleanConstant().value().equals(Boolean.FALSE)) {
                return getSecondOption().evaluate(context);
            }
        }

        throw new IllegalArgumentException(String.format("TernaryFunction called with wrong arguments: %s %s %s",
                getCondition(), getFirstOption(), getSecondOption()));
    }


    private TemplateExpression getCondition() {
        return getParameters().get(0);
    }


    private TemplateExpression getFirstOption() {
        return getParameters().get(1);
    }


    private TemplateExpression getSecondOption() {
        return getParameters().get(1);
    }

}
