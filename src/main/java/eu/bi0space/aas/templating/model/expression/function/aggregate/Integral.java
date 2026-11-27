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

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.model.expression.TemplateExpression;
import eu.bi0space.aas.templating.model.expression.value.NumberValue;
import eu.bi0space.aas.templating.model.expression.value.Value;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.Function;


/**
 * Computes the integral of time series according to the trapezoidal rule: <a
 * href="https://en.wikipedia.org/wiki/Trapezoidal_rule">...</a>
 */
public class Integral extends AggregateFunction {

    public Integral(List<? extends TemplateExpression> arguments) {
        super(arguments);
    }


    @Override
    public void validate(List<Value> parameters) {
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
