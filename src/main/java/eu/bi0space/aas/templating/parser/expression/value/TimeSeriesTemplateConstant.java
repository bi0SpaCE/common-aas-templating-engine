package eu.bi0space.aas.templating.parser.expression.value;

import java.util.Map;


public record TimeSeriesTemplateConstant<T>(Map<Long, T> value) implements TemplateConstant {
    @Override
    public boolean isTimeSeries() {
        return true;
    }


    @Override
    public Map<Long, Object> asTimeSeries() {
        return (Map<Long, Object>) value;
    }
}
