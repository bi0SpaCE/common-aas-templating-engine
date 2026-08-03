package eu.bi0space.aas.templating.parser.expression.value;

import java.util.Map;


public record TimeSeriesValue<T>(Map<Number, T> value) implements Value {

    @Override
    public boolean isTimeSeries() {
        return true;
    }


    @Override
    public Map<Number, Object> asTimeSeries() {
        return (Map<Number, Object>) value;
    }


    @Override
    public Map<Number, T> value() {
        return value;
    }
}
