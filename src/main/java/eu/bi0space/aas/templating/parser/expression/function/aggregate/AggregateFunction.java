package eu.bi0space.aas.templating.parser.expression.function.aggregate;

import eu.bi0space.aas.templating.parser.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.DateTimeTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.NumberTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.StringTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.stream.Collectors;


public abstract class AggregateFunction extends UnconditionalFunction {

    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        // Only support aggregation of  time series if they have the same type
        return parameters.stream().allMatch(p -> !p.isTimeSeries() || p.asTimeSeries().values().stream().map(Object::getClass).distinct().count() == 1);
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
            return new NumberTemplateConstant(aggregateTimeSeries(parameters.get(0)));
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


    private Number aggregateTimeSeries(TemplateConstant constant) {
        Map<Double, Number> ts = constant.asTimeSeries().entrySet().stream()
                .map(e -> Map.entry(e.getKey(), (double) e.getValue()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        return timeSeriesAggregateFunction().apply(ts);
    }


    private StringTemplateConstant aggregateAnything(List<TemplateConstant> constants) {
        List<Object> values = constants.stream().map(Value::value).toList();

        return values
                .stream()
                .reduce(aggregateFunction())
                .map(o -> new StringTemplateConstant(o.toString()))
                .orElseThrow();
    }


    protected Function<List<Double>, TemplateConstant> numberAggregateFunction() {
        throw new UnsupportedOperationException(String.format("%s does not support numbers", this.getClass().getSimpleName()));
    }


    protected BinaryOperator<LocalDateTime> localDateTimeAggregateFunction() {
        throw new UnsupportedOperationException(String.format("%s does not support datetime", this.getClass().getSimpleName()));
    }


    protected <T extends Number> Function<Map<Double, T>, Number> timeSeriesAggregateFunction() {
        throw new UnsupportedOperationException(String.format("%s does not support time series", this.getClass().getSimpleName()));
    }


    protected BinaryOperator<Object> aggregateFunction() {
        throw new UnsupportedOperationException(String.format("%s does not support arbitrary types", this.getClass().getSimpleName()));
    }
}
