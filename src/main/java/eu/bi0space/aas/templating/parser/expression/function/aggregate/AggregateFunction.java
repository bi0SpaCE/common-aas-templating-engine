package eu.bi0space.aas.templating.parser.expression.function.aggregate;

import eu.bi0space.aas.templating.parser.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.DateTimeTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.NumberTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.StringTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.TimeSeriesTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.BinaryOperator;
import java.util.function.Function;


public abstract class AggregateFunction extends UnconditionalFunction {

    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        return                 // Only support aggregation of  time series if they have the same type
                parameters.stream().allMatch(p -> !p.isTimeSeries() || p.asTimeSeries().values().stream().map(Object::getClass).distinct().count() == 1);
    }


    @Override
    protected TemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        if (parameters.stream().allMatch(Value::isNumber)) {
            return aggregateNumbers(parameters);
        }
        else if (parameters.stream().allMatch(Value::isDateTime)) {
            return new DateTimeTemplateConstant(aggregateLocalDateTimes(parameters));
        }
        else if (parameters.stream().allMatch(Value::isTimeSeries)) {
            return new TimeSeriesTemplateConstant<>(aggregateTimeSeries(parameters));
        }
        else {
            return aggregateAnything(parameters);
        }
    }


    private TemplateConstant aggregateNumbers(List<TemplateConstant> constants) {
        List<Number> numbers = constants.stream().map(Value::asNumber).toList();
        TemplateConstant result = numberAggregateFunction().apply(numbers.stream().map(Number::doubleValue).toList());
        // Any argument of max(...) is double? return double
        if (numbers.stream().allMatch(n -> n.longValue() == n.doubleValue()) && result.isNumber()) {
            return new NumberTemplateConstant(result.asNumber().longValue());
        }
        return result;
    }


    private LocalDateTime aggregateLocalDateTimes(List<TemplateConstant> constants) {
        List<LocalDateTime> localDateTimes = constants.stream().map(Value::asLocalDateTime).toList();

        return localDateTimes
                .stream()
                .reduce(localDateTimeAggregateFunction())
                .orElseThrow();
    }


    private Map<Long, ?> aggregateTimeSeries(List<TemplateConstant> constants) {
        throw new UnsupportedOperationException("Aggregating time series not yet supported");
        /*List<? extends Map<Long, ?>> timeSeriesUntyped = constants.stream().map(Value::asTimeSeries).toList();
        Class<?> clazz = timeSeriesUntyped.get(0).values().stream().findFirst().orElseThrow().getClass();
        List<? extends Map<Long, ?>> timeSeries = timeSeriesUntyped.stream()
                .map(ts ->
                        ts.entrySet().stream()
                                .map(entry -> new AbstractMap.SimpleEntry<>((Long)entry.getKey(), clazz.cast(entry.getValue()))))
                .collect(Collectors.toMap(e->e, Map.Entry::getValue))
                .toList();

        List<Map<Long, ?>> timeSeriesSingleType = timeSeries.

        return timeSeries
                .stream()
                .reduce(timeSeriesAggregateFunction()).stream()
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));*/
    }


    private StringTemplateConstant aggregateAnything(List<TemplateConstant> constants) {
        List<Object> values = constants.stream().map(Value::value).toList();

        return values
                .stream()
                .reduce(aggregateFunction())
                .map(o -> new StringTemplateConstant(o.toString()))
                .orElseThrow();
    }


    protected abstract Function<List<Double>, TemplateConstant> numberAggregateFunction();


    protected BinaryOperator<LocalDateTime> localDateTimeAggregateFunction() {
        throw new UnsupportedOperationException(String.format("%s does not support datetime", this.getClass().getSimpleName()));

    }


    protected BinaryOperator<TimeSeriesTemplateConstant<?>> timeSeriesAggregateFunction() {
        throw new UnsupportedOperationException(String.format("%s does not support time series", this.getClass().getSimpleName()));
    }


    protected BinaryOperator<Object> aggregateFunction() {
        throw new UnsupportedOperationException(String.format("%s does not support arbitrary types", this.getClass().getSimpleName()));
    }
}
