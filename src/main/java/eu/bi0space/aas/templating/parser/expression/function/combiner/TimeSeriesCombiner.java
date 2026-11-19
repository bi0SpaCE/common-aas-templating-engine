package eu.bi0space.aas.templating.parser.expression.function.combiner;

import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.parser.expression.value.DateTimeValue;
import eu.bi0space.aas.templating.parser.expression.value.TimeSeriesValue;
import eu.bi0space.aas.templating.parser.expression.value.Value;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;


public class TimeSeriesCombiner extends CombinerFunction {
    @Override
    public void validate(List<Value> parameters) {
        if (IntStream.range(0, parameters.size())
                .filter(n -> n % 2 == 1)
                .mapToObj(parameters::get)
                .allMatch(Value::isNumber) &&
                IntStream.range(0, parameters.size())
                        .filter(n -> n % 2 == 0)
                        .mapToObj(parameters::get)
                        .allMatch(Value::isDateTime) &&
                parameters.size() % 2 == 0) {
            return;
        }
        doThrow(parameters);
    }

    @Override
    public Value eval(EvaluationContext context, List<Value> parameters) {
        Map<DateTimeValue, Double> timeSeries = new HashMap<>();

        for (int i = 0; i < parameters.size() - 1; i += 2) {
            timeSeries.put((DateTimeValue) parameters.get(i), parameters.get(i + 1).asNumber().doubleValue());
        }

        return new TimeSeriesValue(timeSeries);
    }

    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
