package eu.bi0space.aas.templating.parser.expression.value;

import java.util.Map;


public record TimeSeriesConstant<T>(Map<Long, T> value) implements Constant {
    @Override
    public boolean isTimeSeries() {
        return true;
    }


    @Override
    public TimeSeriesConstant<?> asTimeSeriesConstant() {
        return this;
    }
}
