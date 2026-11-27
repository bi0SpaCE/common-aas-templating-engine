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

import eu.bi0space.aas.templating.model.expression.StringValue;
import eu.bi0space.aas.templating.model.expression.TemplateExpression;
import eu.bi0space.aas.templating.model.expression.TimeSeriesValue;
import eu.bi0space.aas.templating.model.expression.Value;
import eu.bi0space.aas.templating.model.expression.Values;
import eu.bi0space.aas.templating.model.expression.Values.Series;
import eu.bi0space.aas.templating.model.expression.VariadicFunction;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * Merges time series, or concatenates the text of any other values.
 */
public record Concat(List<TemplateExpression> arguments) implements VariadicFunction {

    public Concat {
        arguments = List.copyOf(arguments);
    }


    @Override
    public String name() {
        return "CONCAT";
    }


    @Override
    public Value apply(List<Value> values) {
        if (Values.classify(values) instanceof Series(Map<Instant, Double> series)) {
            return new TimeSeriesValue(series);
        }
        return new StringValue(values.stream().map(value -> String.valueOf(value.value())).collect(Collectors.joining()));
    }
}
