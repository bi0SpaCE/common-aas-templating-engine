package eu.bi0space.aas.templating.parser.expression.function;

import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import eu.bi0space.aas.templating.parser.expression.TemplateExpression;
import eu.bi0space.aas.templating.parser.expression.value.Value;


public class TernaryFunction extends Function {

    public Value evaluate(EvaluationContext context) throws EnvironmentCommunicationException {
        if (getParameters().isEmpty()) {
            throw new MalformedTemplateExpressionException("Function called without parameters");
        }
        if (getParameters().size() == 1) {
            // No actual ternary, simply evaluate the parameter.
            return getCondition().evaluate(context);
        }
        else if (getParameters().size() == 3) {
            Value conditionResult = getCondition().evaluate(context);
            if (conditionResult.isBoolean() && conditionResult.asBoolean().equals(Boolean.TRUE)) {
                return getFirstOption().evaluate(context);
            }
            else if (conditionResult.isBoolean() && conditionResult.asBoolean().equals(Boolean.FALSE)) {
                return getSecondOption().evaluate(context);
            }
        }

        throw new MalformedTemplateExpressionException(String.format("TernaryFunction called with wrong arguments: %s %s %s",
                getCondition(), getFirstOption(), getSecondOption()));
    }


    private TemplateExpression getCondition() {
        return getParameters().get(0);
    }


    private TemplateExpression getFirstOption() {
        return getParameters().get(1);
    }


    private TemplateExpression getSecondOption() {
        return getParameters().get(2);
    }


    @Override
    public void accept(TemplateExpressionVisitor v) {
        v.visit(this);
    }
}
