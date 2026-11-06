package eu.bi0space.aas.templating.parser.expression.function.unary;

import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.parser.expression.value.NumberValue;
import eu.bi0space.aas.templating.parser.expression.value.Value;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;

import java.util.List;


public class NegateNumber extends UnaryFunction {

    @Override
    public void validate(List<Value> parameters) {
        super.validate(parameters);
        if (!parameters.get(0).isNumber()) {
            doThrow(parameters);
        }
    }


    @Override
    public NumberValue eval(EvaluationContext context, List<Value> parameters) {
        Number n = parameters.get(0).asNumber();
        if (n.longValue() == n.doubleValue()) {
            return new NumberValue(-n.longValue());
        }
        return new NumberValue(-n.doubleValue());
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
