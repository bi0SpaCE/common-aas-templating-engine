package eu.bi0space.aas.templating.parser.expression.function.aggregate;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.Constant;
import eu.bi0space.aas.templating.parser.expression.value.DateTimeConstant;
import eu.bi0space.aas.templating.parser.expression.value.NumberConstant;

import java.util.List;


public class Min extends AggregateFunction {

    @Override
    protected boolean validate(List<Constant> parameters) {
        if (!super.validate(parameters)) {
            return false;
        }
        Constant first = parameters.getFirst();
        return first.isNumber() || first.isDateTime();
    }


    @Override
    protected Constant eval(EvaluationContext context, List<Constant> parameters) {
        return parameters.getFirst().isNumber()
                ? minNumber(parameters.stream().map(Constant::asNumberConstant).toList())
                : minDateTime(parameters.stream().map(Constant::asDateTimeConstant).toList());
    }


    private NumberConstant minNumber(List<NumberConstant> numbers) {
        return numbers.stream()
                .map(NumberConstant::value)
                .map(Number::doubleValue)
                .reduce(Math::min)
                .map(NumberConstant::new)
                .orElseThrow();
    }


    private DateTimeConstant minDateTime(List<DateTimeConstant> dateTimes) {
        return dateTimes.stream()
                .map(DateTimeConstant::dateTime)
                .sorted()
                .findFirst()
                .map(DateTimeConstant::new)
                .orElseThrow();
    }

}
