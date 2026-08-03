package eu.bi0space.aas.templating.parser.expression.function.unary;

import eu.bi0space.aas.templating.parser.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.NumberValue;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.List;


public class NegateNumber extends UnaryFunction {

    @Override
    protected boolean validate(List<Value> parameters) {
        return super.validate(parameters) && parameters.get(0).isNumber();
    }


    @Override
    protected NumberValue eval(EvaluationContext context, List<Value> parameters) {
        Number n = parameters.get(0).asNumber();
        if (n.longValue() == n.doubleValue()) {
            return new NumberValue(-n.longValue());
        }
        return new NumberValue(-n.doubleValue());
    }
}
