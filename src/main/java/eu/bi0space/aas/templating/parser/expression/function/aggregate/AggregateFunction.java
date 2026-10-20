package eu.bi0space.aas.templating.parser.expression.function.aggregate;

import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.DateTimeValue;
import eu.bi0space.aas.templating.parser.expression.value.NumberValue;
import eu.bi0space.aas.templating.parser.expression.value.StringValue;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BinaryOperator;
import java.util.function.Function;


public abstract class AggregateFunction extends UnconditionalFunction {

    @Override
    protected void validate(List<Value> parameters) {
        // Only support aggregation of  time series if they have the same type
        if (!parameters.stream().allMatch(p -> !p.isTimeSeries() ||
                p.asTimeSeries().stream()
                        .map(Map.Entry::getValue)
                        .map(Object::getClass)
                        .distinct().count() == 1)) {
            doThrow(parameters);
        }
    }


    @Override
    protected Value eval(EvaluationContext context, List<Value> parameters) {
        if (parameters.stream().allMatch(Value::isNumber)) {
            return aggregateNumbers(parameters);
        }
        else if (parameters.stream().allMatch(Value::isDateTime)) {
            return new DateTimeValue(aggregateLocalDateTimes(parameters));
        }
        else if (parameters.stream().allMatch(Value::isTimeSeries)) {
            return new NumberValue(aggregateTimeSeries(parameters.get(0)));
        }
        else {
            return aggregateAnything(parameters);
        }
    }


    private Value aggregateNumbers(List<Value> constants) {
        List<Number> numbers = constants.stream().map(Value::asNumber).toList();
        Value result = numberAggregateFunction().apply(numbers.stream().map(Number::doubleValue).toList());
        // Any argument of max(...) is double? return double
        if (numbers.stream().allMatch(n -> n.longValue() == n.doubleValue()) && result.isNumber()) {
            return new NumberValue(result.asNumber().longValue());
        }
        return result;
    }


    private LocalDateTime aggregateLocalDateTimes(List<Value> constants) {
        List<LocalDateTime> localDateTimes = constants.stream().map(Value::asLocalDateTime).toList();

        return localDateTimes
                .stream()
                .reduce(localDateTimeAggregateFunction())
                .orElseThrow();
    }


    private Number aggregateTimeSeries(Value constant) {
        List<Map.Entry<Value, Value>> ts = new ArrayList<>(constant.asTimeSeries());
        return timeSeriesAggregateFunction().apply(ts);
    }


    private StringValue aggregateAnything(List<Value> constants) {
        List<Object> values = constants.stream().map(Value::value).toList();

        return values
                .stream()
                .reduce(aggregateFunction())
                .map(o -> new StringValue(o.toString()))
                .orElseThrow();
    }


    protected Function<List<Double>, Value> numberAggregateFunction() {
        throw new UnsupportedOperationException(String.format("%s does not support numbers", this.getClass().getSimpleName()));
    }


    protected BinaryOperator<LocalDateTime> localDateTimeAggregateFunction() {
        throw new UnsupportedOperationException(String.format("%s does not support datetime", this.getClass().getSimpleName()));
    }


    protected <T extends Value, U extends Value> Function<List<Map.Entry<T, U>>, Number> timeSeriesAggregateFunction() {
        throw new UnsupportedOperationException(String.format("%s does not support time series", this.getClass().getSimpleName()));
    }


    protected BinaryOperator<Object> aggregateFunction() {
        throw new UnsupportedOperationException(String.format("%s does not support arbitrary types", this.getClass().getSimpleName()));
    }
}
