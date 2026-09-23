package eu.bi0space.aas.templating.parser.expression.value;

import java.util.Map;


public record TimeSeriesValue<T extends Value, U extends Value>(Map<T, U> value) implements Value {

    @Override
    public boolean isTimeSeries() {
        return true;
    }


    @Override
    public Map<Value, Value> asTimeSeries() {
        return (Map<Value, Value>) value;
    }


    @Override
    public Map<T, U> value() {
        return value;
    }
}
