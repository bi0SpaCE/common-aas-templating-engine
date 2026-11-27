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
import eu.bi0space.aas.templating.model.expression.Value;
import eu.bi0space.aas.templating.model.expression.Values;
import eu.bi0space.aas.templating.model.expression.Values.Instants;
import eu.bi0space.aas.templating.model.expression.Values.Mixed;
import eu.bi0space.aas.templating.model.expression.Values.Numbers;
import eu.bi0space.aas.templating.model.expression.Values.Series;
import eu.bi0space.aas.templating.model.expression.VariadicFunction;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;


/**
 * Mean of numbers or of the samples of time series.
 */
public record Avg(List<TemplateExpression> arguments) implements VariadicFunction {

    public Avg {
        arguments = List.copyOf(arguments);
    }


    @Override
    public String name() {
        return "AVG";
    }


    @Override
    public Value apply(List<Value> values) {
        return switch (Values.classify(values)) {
            case Numbers(List<Number> numbers) -> new NumberValue(numbers.stream().mapToDouble(Number::doubleValue).average().orElseThrow());
            case Series(Map<Instant, Double> series) -> new NumberValue(mean(Values.samples(this, series)));
            case Instants instants -> throw unsupported(values);
            case Mixed mixed -> throw unsupported(values);
        };
    }


    private static double mean(Collection<Double> samples) {
        return samples.stream().mapToDouble(Double::doubleValue).average().orElseThrow();
    }
}
