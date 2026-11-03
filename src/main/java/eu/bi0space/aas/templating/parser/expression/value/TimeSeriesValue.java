package eu.bi0space.aas.templating.parser.expression.value;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;

import java.util.List;
import java.util.Map;


public record TimeSeriesValue<T extends Value, U extends Value>(List<Map.Entry<T, U>> value) implements Value {

    @Override
    public boolean isTimeSeries() {
        return true;
    }


    @Override
    @SuppressWarnings("unchecked")
    public List<Map.Entry<Value, Value>> asTimeSeries() {
        return (List<Map.Entry<Value, Value>>) (List<?>) value;
    }


    @Override
    public List<Map.Entry<T, U>> value() {
        return value;
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
