package eu.bi0space.aas.templating.model.expression.function.aggregate;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.model.expression.value.NumberValue;
import eu.bi0space.aas.templating.model.expression.value.Value;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;


public class Avg extends AggregateFunction {

    @Override
    public void validate(List<Value> parameters) {
        super.validate(parameters);
        if (parameters.stream().map(Object::getClass).distinct().count() != 1 ||
                !parameters.getFirst().isNumber()) {
            doThrow(parameters);
        }
    }

    @Override
    protected Function<List<Double>, Value> numberAggregateFunction() {
        return x -> new NumberValue(x.stream().reduce(Double::sum).map(n -> n / x.size()).orElseThrow());
    }

    @Override
    protected Function<Map<Instant, Double>, Value> timeSeriesAggregateFunction() {
        return ts -> new NumberValue(ts.values().stream().reduce(Double::sum).map(res -> res / ts.size()).orElseThrow());
    }

    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
