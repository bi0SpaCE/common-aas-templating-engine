package eu.bi0space.aas.templating.parser.expression.function.aggregate;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.NumberTemplateConstant;

import java.util.List;


public class Avg extends AggregateFunction {

    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        if (!super.validate(parameters)) {
            return false;
        }
        TemplateConstant first = parameters.get(0);
        return first.isNumber();
    }


    @Override
    protected TemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        return avgNumber(parameters.stream().map(TemplateConstant::asNumberConstant).toList());
    }


    private NumberTemplateConstant avgNumber(List<NumberTemplateConstant> numbers) {
        return numbers.stream()
                .map(NumberTemplateConstant::value)
                .map(Number::doubleValue)
                .reduce(Double::sum)
                .map(d -> d / numbers.size())
                .map(NumberTemplateConstant::new)
                .orElseThrow();
    }
}
