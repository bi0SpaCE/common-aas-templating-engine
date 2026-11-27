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
import eu.bi0space.aas.templating.model.expression.value.StringValue;
import eu.bi0space.aas.templating.model.expression.value.TimeSeriesValue;
import eu.bi0space.aas.templating.model.expression.value.Value;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.stream.Collectors;


public class Concat extends AggregateFunction {

    public Concat(List<? extends TemplateExpression> arguments) {
        super(arguments);
    }


    @Override
    public void validate(List<Value> parameters) {}


    @Override
    protected Function<List<Double>, Value> numberAggregateFunction() {
        return x -> new StringValue(x.stream().reduce("", (a, b) -> a.concat(b.toString()), String::concat));
    }


    @Override
    protected BinaryOperator<Object> aggregateFunction() {
        return (x, y) -> x.toString().concat(y.toString());
    }


    @Override
    protected Function<Map<Instant, Double>, Value> timeSeriesAggregateFunction() {
        return TimeSeriesValue::new;
    }


    @Override
    protected Function<List<Map<Instant, Double>>, Value> multiTimeSeriesAggregateFunction() {
        return Concat::concat;
    }


    public static Value concat(List<Map<Instant, Double>> multipleTimeSeries) {
        return new TimeSeriesValue(multipleTimeSeries.stream()
                .flatMap(m -> m.entrySet().stream())
                // For duplicate keys, take the one closer to the start of the list
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a)));

    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
