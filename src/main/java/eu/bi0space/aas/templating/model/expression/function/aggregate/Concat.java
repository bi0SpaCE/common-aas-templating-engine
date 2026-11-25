package eu.bi0space.aas.templating.model.expression.function.aggregate;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.model.expression.value.StringValue;
import eu.bi0space.aas.templating.model.expression.value.TimeSeriesValue;
import eu.bi0space.aas.templating.model.expression.value.Value;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.stream.Collectors;


public class Concat extends AggregateFunction {

    @Override
    public void validate(List<Value> parameters) {
        super.validate(parameters);
    }

    @Override
    protected Function<List<Double>, Value> numberAggregateFunction() {
        return x -> new StringValue(x.stream().reduce("", (a, b) -> a.concat(b.toString()), String::concat));
    }

    @Override
    protected BinaryOperator<Object> aggregateFunction() {
        return (x, y) -> x.toString().concat(y.toString());
    }

    @Override
    protected Function<List<Map<Instant, Double>>, Value> multiTimeSeriesAggregateFunction() {
        return Concat::concat;
    }

    public static Value concat(List<Map<Instant, Double>> multipleTimeSeries) {
        return new TimeSeriesValue(multipleTimeSeries.stream()
                .flatMap(m -> m.entrySet().stream())
                // For duplicate keys, take the one closer to the start of the list
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a)));

    }

    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
