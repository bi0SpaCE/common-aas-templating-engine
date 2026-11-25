package eu.bi0space.aas.templating.model.expression.function.aggregate;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.model.expression.value.NumberValue;
import eu.bi0space.aas.templating.model.expression.value.Value;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;

import java.time.Instant;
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
        if (parameters.size() != 1 || !parameters.getFirst().isTimeSeries()) {
            doThrow(parameters);
        }
    }

    @Override
    protected Function<Map<Instant, Double>, Value> timeSeriesAggregateFunction() {
        return ts -> {
            List<Map.Entry<Instant, Double>> sortedTs = ts.entrySet().stream()
                    .sorted(Map.Entry.comparingByKey())
                    .toList();

            double result = 0.0;

            // use the relative time slot between two measurements as width.
            double totalTime = sortedTs.getLast().getKey().toEpochMilli() - sortedTs.getFirst().getKey().toEpochMilli();
            for (int i = 0; i < sortedTs.size() - 1; i++) {
                var tZero = sortedTs.get(i);
                var tOne = sortedTs.get(i + 1);
                double x = (tOne.getKey().toEpochMilli() - tZero.getKey().toEpochMilli()) / totalTime;
                double y = (tOne.getValue() + tZero.getValue()) / 2.0;
                result += x * y;
            }

            return new NumberValue(result);
        };
    }

    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
