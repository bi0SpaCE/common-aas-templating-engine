package eu.bi0space.aas.templating.parser.expression.value;

import java.util.Map;


public record TimeSeriesTemplateConstant<T>(Map<Double, T> value) implements TemplateConstant {


    @Override
    public boolean isTimeSeries() {
        return true;
    }


    @Override
    public Map<Double, Object> asTimeSeries() {
        return (Map<Double, Object>) value;
    }


    @Override
    public Map<Double, T> value() {
        return value;
    }
}
