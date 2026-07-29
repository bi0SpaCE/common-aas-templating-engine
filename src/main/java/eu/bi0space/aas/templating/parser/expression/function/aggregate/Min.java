package eu.bi0space.aas.templating.parser.expression.function.aggregate;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.DateTimeTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.NumberTemplateConstant;

import java.util.List;


public class Min extends AggregateFunction {

    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        if (!super.validate(parameters)) {
            return false;
        }
        TemplateConstant first = parameters.get(0);
        return first.isNumber() || first.isDateTime();
    }


    @Override
    protected TemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        return parameters.get(0).isNumber()
                ? minNumber(parameters.stream().map(TemplateConstant::asNumberConstant).toList())
                : minDateTime(parameters.stream().map(TemplateConstant::asDateTimeConstant).toList());
    }


    private NumberTemplateConstant minNumber(List<NumberTemplateConstant> numbers) {
        return numbers.stream()
                .map(NumberTemplateConstant::value)
                .map(Number::doubleValue)
                .reduce(Math::min)
                .map(NumberTemplateConstant::new)
                .orElseThrow();
    }


    private DateTimeTemplateConstant minDateTime(List<DateTimeTemplateConstant> dateTimes) {
        return dateTimes.stream()
                .map(DateTimeTemplateConstant::dateTime)
                .sorted()
                .findFirst()
                .map(DateTimeTemplateConstant::new)
                .orElseThrow();
    }

}
