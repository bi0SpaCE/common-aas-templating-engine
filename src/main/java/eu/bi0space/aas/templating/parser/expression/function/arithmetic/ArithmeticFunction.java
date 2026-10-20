package eu.bi0space.aas.templating.parser.expression.function.arithmetic;

import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.NumberValue;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.List;
import java.util.function.BinaryOperator;


public abstract class ArithmeticFunction extends UnconditionalFunction {
    @Override
    protected void validate(List<Value> parameters) {
        if (!parameters.stream().allMatch(Value::isNumber) || parameters.size() != 2) {
            doThrow(parameters);
        }
    }


    @Override
    protected Value eval(EvaluationContext context, List<Value> parameters) {
        return new NumberValue(getFunction().apply(parameters.get(0).asNumber().doubleValue(), parameters.get(1).asNumber().doubleValue()));
    }


    protected abstract BinaryOperator<Double> getFunction();
}
