package eu.bi0space.aas.templating.parser.expression.function.aggregate;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.parser.expression.value.DateTimeValue;
import eu.bi0space.aas.templating.parser.expression.value.Value;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;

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
        if (parameters.size() != 1 || !parameters.get(0).isTimeSeries()) {
            doThrow(parameters);
        }
    }

    @Override
    protected Function<Map<DateTimeValue, Double>, Number> timeSeriesAggregateFunction() {
        return ts -> {
            List<Map.Entry<DateTimeValue, Double>> sortedTs = ts.entrySet().stream()
                    .sorted((x, y) -> x.getKey().compareTo(y.getKey()))
                    .toList();

            double result = 0.0;

            // If the x-axis is of type datetime, we use the relative time slot between two measurements as width.
            // If the x-axis is of type number, we simply use the distance of the two measurements as width.
            double totalTime = sortedTs.get(0).getKey().distanceTo(sortedTs.get(sortedTs.size() - 1).getKey());
            for (int i = 0; i < sortedTs.size() - 1; i++) {
                var tZero = sortedTs.get(i);
                var tOne = sortedTs.get(i + 1);
                double x = (tOne.getKey().distanceTo(tZero.getKey())) / totalTime;
                double y = (tOne.getValue() + tZero.getValue()) / 2.0;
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
