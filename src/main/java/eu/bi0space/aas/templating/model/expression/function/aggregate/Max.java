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
import eu.bi0space.aas.templating.model.expression.value.DateTimeValue;
import eu.bi0space.aas.templating.model.expression.value.NumberValue;
import eu.bi0space.aas.templating.model.expression.value.Value;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.BinaryOperator;
import java.util.function.Function;


public class Max extends AggregateFunction {

    public Max(List<? extends TemplateExpression> arguments) {
        super(arguments);
    }


    @Override
    public void validate(List<Value> parameters) {
        if (parameters.stream().map(Object::getClass).distinct().count() != 1 ||
                (!parameters.stream().allMatch(Value::isNumber) && !parameters.stream().allMatch(Value::isInstant) && !parameters.stream().allMatch(Value::isTimeSeries))) {
            doThrow(parameters);
        }
    }


    @Override
    protected Function<List<Double>, Value> numberAggregateFunction() {
        return x -> new NumberValue(x.stream().reduce(Math::max).orElseThrow());
    }


    @Override
    protected BinaryOperator<DateTimeValue> dateTimeValueAggregateFunction() {
        return (x, y) -> x.asInstant().isAfter(y.asInstant()) ? x : y;
    }


    @Override
    protected Function<Map<Instant, Double>, Value> timeSeriesAggregateFunction() {
        return ts -> new NumberValue(ts.values().stream()
                .max(Double::compareTo)
                .orElseThrow(() -> new RuntimeException("Cannot compute max of empty time series")));
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
