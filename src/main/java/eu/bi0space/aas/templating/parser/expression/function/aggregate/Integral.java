package eu.bi0space.aas.templating.parser.expression.function.aggregate;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.AbstractMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;


/**
 * Computes the integral of time series according to the trapezoidal rule: <a href="https://en.wikipedia.org/wiki/Trapezoidal_rule">...</a>
 */
public class Integral extends AggregateFunction {

    @Override
    public void validate(List<Value> parameters) {
        super.validate(parameters);
        if (
            // Time series needs to have Number in order to calc integral
                (parameters.get(0).isTimeSeries() &&
                        !parameters.get(0).asTimeSeries().stream().map(Map.Entry::getValue).allMatch(Value::isNumber))) {
            doThrow(parameters);
        }
    }


    @Override
    protected <T extends Value, U extends Value> Function<List<Map.Entry<T, U>>, Number> timeSeriesAggregateFunction() {
        return ts -> {
            List<AbstractMap.SimpleEntry<T, Number>> sortedTs = ts.stream()
                    .map(e -> new AbstractMap.SimpleEntry<>(e.getKey(), e.getValue().asNumber()))
                    .sorted((x, y) -> x.getKey().compareTo(y.getKey()))
                    .toList();

            double result = 0.0;

            // If the x-axis is of type datetime, we use the relative time slot between two measurements as width.
            // If the x-axis is of type number, we simply use the distance of the two measurements as width.
            double totalTime = sortedTs.get(0).getKey().isDateTime() ? sortedTs.get(0).getKey().distanceTo(sortedTs.get(sortedTs.size() - 1).getKey()) : 1;
            for (int i = 0; i < sortedTs.size() - 1; i++) {
                var tZero = sortedTs.get(i);
                var tOne = sortedTs.get(i + 1);
                double x = (tOne.getKey().distanceTo(tZero.getKey())) / totalTime;
                double y = (tOne.getValue().doubleValue() + tZero.getValue().doubleValue()) / 2.0;
                result += x * y;
            }

            return result;
        };
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
