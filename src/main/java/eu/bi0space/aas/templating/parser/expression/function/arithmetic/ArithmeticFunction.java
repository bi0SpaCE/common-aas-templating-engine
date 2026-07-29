package eu.bi0space.aas.templating.parser.expression.function.arithmetic;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.Constant;
import eu.bi0space.aas.templating.parser.expression.value.NumberConstant;

import java.util.List;


public abstract class ArithmeticFunction extends UnconditionalFunction {
    @Override
    protected boolean validate(List<Constant> parameters) {
        return parameters.stream().allMatch(Constant::isNumber) && parameters.size() > 1;
    }


    @Override
    protected Constant eval(EvaluationContext context, List<Constant> parameters) {
        List<Double> numbers = parameters.stream()
                .map(Constant::asNumberConstant)
                .map(NumberConstant::value)
                .map(Number::doubleValue)
                .toList();

        return new NumberConstant(compute(numbers));
    }


    protected abstract Double compute(List<Double> numbers);
}
