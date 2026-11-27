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

import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.model.expression.TemplateExpression;
import eu.bi0space.aas.templating.model.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.model.expression.value.DateTimeValue;
import eu.bi0space.aas.templating.model.expression.value.NumberValue;
import eu.bi0space.aas.templating.model.expression.value.StringValue;
import eu.bi0space.aas.templating.model.expression.value.Value;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.function.BinaryOperator;
import java.util.function.Function;


public abstract class AggregateFunction extends UnconditionalFunction {

    protected AggregateFunction(List<? extends TemplateExpression> arguments) {
        super(arguments);
    }


    @Override
    public Value eval(EvaluationContext context, List<Value> parameters) {
        if (parameters.stream().allMatch(Value::isNumber)) {
            return aggregateNumbers(parameters);
        }
        else if (parameters.stream().allMatch(Value::isInstant)) {
            return aggregateInstants(parameters);
        }
        else if (parameters.stream().allMatch(Value::isTimeSeries)) {
            if (parameters.size() > 1) {
                return aggregateMultiTimeSeries(parameters);
            }
            return aggregateTimeSeries(parameters.getFirst());
        }
        else {
            return aggregateAnything(parameters);
        }
    }


    private Value aggregateNumbers(List<Value> constants) {
        List<Number> numbers = constants.stream().map(Value::asNumber).toList();
        Value result = numberAggregateFunction().apply(numbers.stream().map(Number::doubleValue).toList());
        // Any argument of max(...) is double? return double
        if (numbers.stream().allMatch(n -> n.longValue() == n.doubleValue()) && result.isNumber()) {
            return new NumberValue(result.asNumber().longValue());
        }
        return result;
    }


    private Value aggregateInstants(List<Value> constants) {
        List<Instant> instants = constants.stream().map(Value::asInstant).toList();

        return instants
                .stream()
                .map(DateTimeValue.class::cast)
                .reduce(dateTimeValueAggregateFunction())
                .orElseThrow();
    }


    private Value aggregateTimeSeries(Value constant) {
        return timeSeriesAggregateFunction().apply(constant.asTimeSeries());
    }


    private Value aggregateMultiTimeSeries(List<Value> constants) {
        return multiTimeSeriesAggregateFunction().apply(constants.stream().map(Value::asTimeSeries).toList());
    }


    private StringValue aggregateAnything(List<Value> constants) {
        List<Object> values = constants.stream().map(Value::value).toList();

        return values
                .stream()
                .reduce(aggregateFunction())
                .map(o -> new StringValue(o.toString()))
                .orElseThrow();
    }


    protected Function<List<Double>, Value> numberAggregateFunction() {
        throw new UnsupportedOperationException(String.format("%s does not support numbers", this.getClass().getSimpleName()));
    }


    protected BinaryOperator<DateTimeValue> dateTimeValueAggregateFunction() {
        throw new UnsupportedOperationException(String.format("%s does not support datetime", this.getClass().getSimpleName()));
    }


    protected Function<Map<Instant, Double>, Value> timeSeriesAggregateFunction() {
        throw new UnsupportedOperationException(String.format("%s does not support time series", this.getClass().getSimpleName()));
    }


    protected Function<List<Map<Instant, Double>>, Value> multiTimeSeriesAggregateFunction() {
        return x -> timeSeriesAggregateFunction().apply(Concat.concat(x).asTimeSeries());
    }


    protected BinaryOperator<Object> aggregateFunction() {
        throw new UnsupportedOperationException(String.format("%s does not support arbitrary types", this.getClass().getSimpleName()));
    }
}
