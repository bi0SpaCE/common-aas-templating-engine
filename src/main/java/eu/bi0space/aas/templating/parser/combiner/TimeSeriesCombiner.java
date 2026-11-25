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
package eu.bi0space.aas.templating.parser.combiner;

import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.model.expression.value.TimeSeriesValue;
import eu.bi0space.aas.templating.model.expression.value.Value;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;

import java.time.Instant;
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
                        .allMatch(Value::isInstant)
                &&
                parameters.size() % 2 == 0) {
            return;
        }
        doThrow(parameters);
    }


    @Override
    public Value eval(EvaluationContext context, List<Value> parameters) {
        Map<Instant, Double> timeSeries = new HashMap<>();

        for (int i = 0; i < parameters.size() - 1; i += 2) {
            timeSeries.put(parameters.get(i).asInstant(), parameters.get(i + 1).asNumber().doubleValue());
        }

        return new TimeSeriesValue(timeSeries);
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
