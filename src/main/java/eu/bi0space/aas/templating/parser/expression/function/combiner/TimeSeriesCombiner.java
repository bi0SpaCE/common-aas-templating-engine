package eu.bi0space.aas.templating.parser.expression.function.combiner;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import eu.bi0space.aas.templating.parser.expression.value.TimeSeriesValue;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;


public class TimeSeriesCombiner extends CombinerFunction {
    @Override
    public void validate(List<Value> parameters) {
        if (!IntStream.range(0, parameters.size())
                .filter(n -> n % 2 == 1)
                .mapToObj(parameters::get)
                .allMatch(Value::isNumber) ||
                parameters.size() % 2 != 0) {
            doThrow(parameters);
        }
    }


    @Override
    public Value eval(EvaluationContext context, List<Value> parameters) {
        List<Map.Entry<Value, Value>> timeSeries = new ArrayList<>();

        for (int i = 0; i < parameters.size() - 1; i += 2) {
            timeSeries.add(Map.entry(parameters.get(i), parameters.get(i + 1)));
        }

        return new TimeSeriesValue<>(timeSeries);
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
