package eu.bi0space.aas.templating.parser.expression.function.arithmetic;

import eu.bi0space.aas.templating.parser.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.NumberValue;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.List;
import java.util.function.BinaryOperator;


public abstract class ArithmeticFunction extends UnconditionalFunction {
    @Override
    protected boolean validate(List<Value> parameters) {
        return parameters.stream().allMatch(Value::isNumber) && parameters.size() == 2;
    }


    @Override
    protected Value eval(EvaluationContext context, List<Value> parameters) {
        List<Number> numbers = parameters.stream()
                .map(Value::asNumber)
                .toList();

        List<Double> doubles = numbers.stream().map(Number::doubleValue).toList();

        Double result = doubles
                .subList(1, numbers.size()).stream()
                .reduce(doubles.get(0), getFunction());

        if (numbers.stream().allMatch(Long.class::isInstance) && result.longValue() == result) {
            return new NumberValue(result.longValue());
        }
        return new NumberValue(result);
    }


    protected abstract BinaryOperator<Double> getFunction();

}
