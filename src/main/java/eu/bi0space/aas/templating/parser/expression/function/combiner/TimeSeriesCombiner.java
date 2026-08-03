package eu.bi0space.aas.templating.parser.expression.function.combiner;

import eu.bi0space.aas.templating.parser.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.TimeSeriesTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;


public class TimeSeriesCombiner extends UnconditionalFunction {
    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        return IntStream.range(0, parameters.size())
                .filter(n -> n % 2 == 0)
                .mapToObj(parameters::get)
                .allMatch(Value::isNumber) &&
                parameters.size() % 2 == 0;
    }


    @Override
    protected TemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        Map<Double, Object> timeSeriesMap = new HashMap<>();

        for (int i = 0; i < parameters.size() - 1; i += 2) {
            timeSeriesMap.put(parameters.get(i).asNumber().doubleValue(), parameters.get(i + 1).value());
        }

        return new TimeSeriesTemplateConstant<>(timeSeriesMap);
    }
}
