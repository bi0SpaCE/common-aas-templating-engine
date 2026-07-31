package eu.bi0space.aas.templating.parser.expression.function.aggregate;

import eu.bi0space.aas.templating.parser.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.NumberTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;

import java.util.List;
import java.util.function.Function;


public class Avg extends AggregateFunction {

    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        return super.validate(parameters) &&
                parameters.stream().map(Object::getClass).distinct().count() == 1 &&
                parameters.get(0).isNumber();
    }


    @Override
    protected TemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        return avgNumber(parameters.stream().map(TemplateConstant::asNumber).toList());
    }


    @Override
    protected Function<List<Double>, TemplateConstant> numberAggregateFunction() {
        return x -> new NumberTemplateConstant(x.stream().reduce(Double::sum).map(n -> n / x.size()).orElseThrow());
    }


    private NumberTemplateConstant avgNumber(List<Number> numbers) {
        return numbers.stream()
                .map(Number::doubleValue)
                .reduce(Double::sum)
                .map(d -> d / numbers.size())
                .map(NumberTemplateConstant::new)
                .orElseThrow();
    }
}
