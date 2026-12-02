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

import eu.bi0space.aas.templating.model.expression.BooleanValue;
import eu.bi0space.aas.templating.model.expression.DateTimeValue;
import eu.bi0space.aas.templating.model.expression.NumberValue;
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


/**
 * Merges time series, or concatenates strings, numbers, booleans and date times as text. Time series cannot be mixed
 * with other values, and elements must be dereferenced first, e.g. with {@code #value}.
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
        StringBuilder text = new StringBuilder();
        for (Value value: values) {
            text.append(switch (value) {
                case StringValue(String string) -> string;
                case NumberValue number -> number.toPlainString();
                case BooleanValue(Boolean bool) -> bool.toString();
                case DateTimeValue(Instant instant) -> instant.toString();
                default -> throw unsupported(values);
            });
        }
        return new StringValue(text.toString());
    }
}
