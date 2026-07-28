package eu.bi0space.aas.templating.parser.expression;

import java.util.Map;

public class TimeSeriesValue<T> {
    private Map<Long, T> values;

    public Map<Long, T> getValues() {
        return values;
    }
}
