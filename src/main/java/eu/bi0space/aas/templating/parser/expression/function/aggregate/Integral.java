package eu.bi0space.aas.templating.parser.expression.function.aggregate;

import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;

import java.util.List;
import java.util.Map;
import java.util.function.Function;


public class Integral extends AggregateFunction {

    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        return super.validate(parameters) &&
                // Time series needs to have Number in order to calc integral
                (!parameters.get(0).isTimeSeries() ||
                        parameters.get(0).asTimeSeries().values().stream().allMatch(Number.class::isInstance));
    }


    @Override
    protected <T extends Number> Function<Map<Double, T>, Number> timeSeriesAggregateFunction() {
        return ts -> {
            List<Map.Entry<Double, T>> sortedTs = ts.entrySet().stream().sorted(Map.Entry.comparingByKey()).toList();

            double result = 0.0;
            for (int i = 0; i < ts.size() - 1; i++) {
                var tZero = sortedTs.get(i);
                var tOne = sortedTs.get(i + 1);
                double x = tOne.getKey() - tZero.getKey();
                double y = (tOne.getValue().doubleValue() + tZero.getValue().doubleValue()) / 2.0;
                result += x * y;
            }

            return result;
        };
    }
}
