package eu.bi0space.aas.templating.parser.expression.function.comparison;

import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.List;


public class GreaterThanEqual extends ComparisonFunction {

    @Override
    protected boolean validate(List<Value> parameters) {
        return super.validate(parameters) && (parameters.stream().allMatch(Value::isNumber) || parameters.stream().allMatch(Value::isDateTime));
    }


    @Override
    protected boolean compare(Value left, Value right) {
        if (left.isNumber()) {
            return left.asNumber().doubleValue() >= right.asNumber().doubleValue();
        }
        else {
            return left.asLocalDateTime().isAfter(right.asLocalDateTime()) || left.asLocalDateTime().isEqual(right.asLocalDateTime());
        }
    }
}
