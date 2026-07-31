package eu.bi0space.aas.templating.parser.expression.function.arithmetic;

import eu.bi0space.aas.templating.parser.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.NumberTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;

import java.util.List;
import java.util.function.BinaryOperator;


public abstract class ArithmeticFunction extends UnconditionalFunction {
    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        return parameters.stream().allMatch(TemplateConstant::isNumber) && parameters.size() == 2;
    }


    @Override
    protected TemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        List<Number> numbers = parameters.stream()
                .map(TemplateConstant::asNumber)
                .toList();

        List<Double> doubles = numbers.stream().map(Number::doubleValue).toList();

        Double result = doubles
                .subList(1, numbers.size()).stream()
                .reduce(doubles.get(0), getFunction());

        if (numbers.stream().allMatch(Long.class::isInstance) && result.longValue() == result) {
            return new NumberTemplateConstant(result.longValue());
        }
        return new NumberTemplateConstant(result);
    }


    protected abstract BinaryOperator<Double> getFunction();

}
