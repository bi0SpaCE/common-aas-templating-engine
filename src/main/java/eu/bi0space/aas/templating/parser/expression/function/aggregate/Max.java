package eu.bi0space.aas.templating.parser.expression.function.aggregate;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.Constant;
import eu.bi0space.aas.templating.parser.expression.value.DateTimeConstant;
import eu.bi0space.aas.templating.parser.expression.value.NumberConstant;

import java.util.List;


public class Max extends AggregateFunction {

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
                ? maxNumber(parameters.stream().map(Constant::asNumberConstant).toList())
                : maxDateTime(parameters.stream().map(Constant::asDateTimeConstant).toList());
    }


    private NumberConstant maxNumber(List<NumberConstant> numbers) {
        return numbers.stream()
                .map(NumberConstant::value)
                .map(Number::doubleValue)
                .reduce(Math::max)
                .map(NumberConstant::new)
                .orElseThrow();
    }


    private DateTimeConstant maxDateTime(List<DateTimeConstant> dateTimes) {
        return dateTimes.stream()
                .map(DateTimeConstant::dateTime)
                .sorted()
                .toList()
                .reversed().stream()
                .findFirst()
                .map(DateTimeConstant::new)
                .orElseThrow();
    }

}
