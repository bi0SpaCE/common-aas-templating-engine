package eu.bi0space.aas.templating.parser.expression.value;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;

import java.util.Map;


public record TimeSeriesValue<T extends Value>(Map<DateTimeValue, T> value) implements Value {

    @Override
    public boolean isTimeSeries() {
        return true;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<DateTimeValue, Value> asTimeSeries() {
        return (Map<DateTimeValue, Value>) value;
    }

    @Override
    public Map<DateTimeValue, T> value() {
        return value;
    }

    @Override
    public <V> V accept(TemplateExpressionVisitor<V> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
