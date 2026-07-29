package eu.bi0space.aas.templating.parser.expression.function.aggregate;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.DateTimeTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.NumberTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


public class Max extends AggregateFunction {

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
                ? maxNumber(parameters.stream().map(TemplateConstant::asNumberConstant).toList())
                : maxDateTime(parameters.stream().map(TemplateConstant::asDateTimeConstant).toList());
    }


    private NumberTemplateConstant maxNumber(List<NumberTemplateConstant> numbers) {
        return numbers.stream()
                .map(NumberTemplateConstant::value)
                .map(Number::doubleValue)
                .reduce(Math::max)
                .map(NumberTemplateConstant::new)
                .orElseThrow();
    }


    private DateTimeTemplateConstant maxDateTime(List<DateTimeTemplateConstant> dateTimes) {
        return dateTimes.stream()
                .map(DateTimeTemplateConstant::dateTime)
                .max(LocalDateTime::compareTo)
                .map(DateTimeTemplateConstant::new)
                .orElseThrow();    }

}
