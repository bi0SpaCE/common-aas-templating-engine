/*
 * Copyright (c) 2024 Fraunhofer IOSB, eine rechtlich nicht selbstaendige
 * Einrichtung der Fraunhofer-Gesellschaft zur Foerderung der angewandten
 * Forschung e.V.
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package eu.bi0space.aas.templating.model.expression.function.aggregate;

import eu.bi0space.aas.templating.model.expression.NumberValue;
import eu.bi0space.aas.templating.model.expression.TemplateExpression;
import eu.bi0space.aas.templating.model.expression.TimeSeriesValue;
import eu.bi0space.aas.templating.model.expression.Value;
import eu.bi0space.aas.templating.model.expression.Values;
import eu.bi0space.aas.templating.model.expression.VariadicFunction;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;


/**
 * Time-weighted average of a time series: the area under the series according to the <a
 * href="https://en.wikipedia.org/wiki/Trapezoidal_rule">trapezoidal rule</a>, divided by the covered time span.
 */
public record TimeAverage(List<TemplateExpression> arguments) implements VariadicFunction {

    public TimeAverage {
        arguments = List.copyOf(arguments);
    }


    @Override
    public String name() {
        return "TIME_AVG";
    }


    @Override
    public Value apply(List<Value> values) {
        if (values.size() != 1 || !(values.getFirst() instanceof TimeSeriesValue(Map<Instant, Double> series))) {
            throw unsupported(values);
        }
        Values.samples(this, series);
        List<Map.Entry<Instant, Double>> sortedTs = series.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .toList();
        if (sortedTs.size() == 1) {
            return new NumberValue(sortedTs.getFirst().getValue());
        }

        double result = 0.0;

        // use the relative time slot between two measurements as width.
        double totalTime = secondsBetween(sortedTs.getFirst().getKey(), sortedTs.getLast().getKey());
        for (int i = 0; i < sortedTs.size() - 1; i++) {
            Map.Entry<Instant, Double> tZero = sortedTs.get(i);
            Map.Entry<Instant, Double> tOne = sortedTs.get(i + 1);
            double x = secondsBetween(tZero.getKey(), tOne.getKey()) / totalTime;
            double y = (tOne.getValue() + tZero.getValue()) / 2.0;
            result += x * y;
        }

        return new NumberValue(result);
    }


    private static double secondsBetween(Instant start, Instant end) {
        Duration duration = Duration.between(start, end);
        return duration.getSeconds() + duration.getNano() * 1e-9;
    }
}
