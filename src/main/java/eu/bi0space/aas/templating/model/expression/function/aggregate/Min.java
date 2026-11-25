package eu.bi0space.aas.templating.model.expression.function.aggregate;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.model.expression.value.DateTimeValue;
import eu.bi0space.aas.templating.model.expression.value.NumberValue;
import eu.bi0space.aas.templating.model.expression.value.TimeSeriesValue;
import eu.bi0space.aas.templating.model.expression.value.Value;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.BinaryOperator;
import java.util.function.Function;


public class Min extends AggregateFunction {

    @Override
    public void validate(List<Value> parameters) {
        super.validate(parameters);
        if (parameters.stream().map(Object::getClass).distinct().count() != 1 ||
                (!parameters.getFirst().isNumber() && !parameters.getFirst().isInstant())) {
            doThrow(parameters);
        }
    }

    @Override
    protected Function<List<Double>, Value> numberAggregateFunction() {
        return x -> new NumberValue(x.stream().reduce(Math::min).orElseThrow());
    }

    @Override
    protected BinaryOperator<DateTimeValue> dateTimeValueAggregateFunction() {
        return (x, y) -> x.asInstant().isBefore(y.asInstant()) ? x : y;
    }

    @Override
    protected Function<Map<Instant, Double>, Value> timeSeriesAggregateFunction() {
        return ts -> new TimeSeriesValue(ts.entrySet().stream().min(Comparator.comparingDouble(Map.Entry::getValue)).orElseThrow());
    }

    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
