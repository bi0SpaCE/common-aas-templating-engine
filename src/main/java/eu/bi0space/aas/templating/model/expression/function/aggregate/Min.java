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

import eu.bi0space.aas.templating.model.expression.DateTimeValue;
import eu.bi0space.aas.templating.model.expression.NumberValue;
import eu.bi0space.aas.templating.model.expression.TemplateExpression;
import eu.bi0space.aas.templating.model.expression.Value;
import eu.bi0space.aas.templating.model.expression.Values;
import eu.bi0space.aas.templating.model.expression.Values.Instants;
import eu.bi0space.aas.templating.model.expression.Values.Mixed;
import eu.bi0space.aas.templating.model.expression.Values.Numbers;
import eu.bi0space.aas.templating.model.expression.Values.Series;
import eu.bi0space.aas.templating.model.expression.VariadicFunction;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Map;


/**
 * Smallest of numbers, date times, or the samples of time series. Integral numbers stay integral.
 */
public record Min(List<TemplateExpression> arguments) implements VariadicFunction {

    public Min {
        arguments = List.copyOf(arguments);
    }


    @Override
    public String name() {
        return "MIN";
    }


    @Override
    public Value apply(List<Value> values) {
        return switch (Values.classify(values)) {
            case Numbers(List<Number> numbers) when numbers.stream().allMatch(NumberValue::isIntegral) ->
                new NumberValue(numbers.stream().mapToLong(Number::longValue).min().orElseThrow());
            case Numbers(List<Number> numbers) -> new NumberValue(numbers.stream().mapToDouble(Number::doubleValue).min().orElseThrow());
            case Instants(List<Instant> instants) -> new DateTimeValue(Collections.min(instants));
            case Series(Map<Instant, Double> series) -> new NumberValue(Collections.min(Values.samples(this, series)));
            case Mixed mixed -> throw unsupported(values);
        };
    }
}
