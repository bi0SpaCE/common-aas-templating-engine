package eu.bi0space.aas.templating.parser.expression.function.arithmetic;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.NumberTemplateConstant;

import java.util.List;


public abstract class ArithmeticFunction extends UnconditionalFunction {
    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        return parameters.stream().allMatch(TemplateConstant::isNumber) && parameters.size() > 1;
    }


    @Override
    protected TemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        List<Double> numbers = parameters.stream()
                .map(TemplateConstant::asNumberConstant)
                .map(NumberTemplateConstant::value)
                .map(Number::doubleValue)
                .toList();

        return new NumberTemplateConstant(compute(numbers));
    }


    protected abstract Double compute(List<Double> numbers);
}
