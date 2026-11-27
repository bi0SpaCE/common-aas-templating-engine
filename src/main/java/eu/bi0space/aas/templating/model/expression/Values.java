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
package eu.bi0space.aas.templating.model.expression;

import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * Helpers to pattern match on lists of {@link Value}s.
 */
public final class Values {

    private Values() {}

    /**
     * Two values, to match both arguments of a binary function in one pattern.
     *
     * @param left the left value
     * @param right the right value
     */
    public record Pair(Value left, Value right) {}

    /**
     * Arguments of the same kind, unwrapped.
     */
    public sealed interface Homogeneous {}

    /**
     * Only numbers.
     *
     * @param numbers the numbers
     */
    public record Numbers(List<Number> numbers) implements Homogeneous {}

    /**
     * Only date times.
     *
     * @param instants the date times
     */
    public record Instants(List<Instant> instants) implements Homogeneous {}

    /**
     * Only time series, merged into one. On duplicate timestamps, the first series wins.
     *
     * @param merged the merged time series
     */
    public record Series(Map<Instant, Double> merged) implements Homogeneous {}

    /**
     * No arguments, or arguments of different kinds.
     *
     * @param values the values
     */
    public record Mixed(List<Value> values) implements Homogeneous {}

    /**
     * Classifies arguments by their kind.
     *
     * @param values the arguments
     * @return the arguments, unwrapped if they share a kind
     */
    public static Homogeneous classify(List<Value> values) {
        if (values.isEmpty()) {
            return new Mixed(values);
        }
        return switch (values.getFirst()) {
            case NumberValue n -> numbers(values);
            case DateTimeValue d -> instants(values);
            case TimeSeriesValue t -> series(values);
            default -> new Mixed(values);
        };
    }


    /**
     * Returns the samples of a time series.
     *
     * @param function the function that needs the samples, for the error message
     * @param series the time series
     * @return the samples
     * @throws MalformedTemplateExpressionException if the time series is empty
     */
    public static Collection<Double> samples(Function function, Map<Instant, Double> series) {
        if (series.isEmpty()) {
            throw new MalformedTemplateExpressionException(String.format("%s of an empty time series", function.name()));
        }
        return series.values();
    }


    /**
     * Returns the number as long if all inputs are integral, else as double.
     *
     * @param inputs the inputs of the computation
     * @param result the result of the computation
     * @return the result
     */
    public static NumberValue keepIntegral(List<Number> inputs, double result) {
        if (inputs.stream().allMatch(n -> n.longValue() == n.doubleValue())) {
            return new NumberValue((long) result);
        }
        return new NumberValue(result);
    }


    private static Homogeneous numbers(List<Value> values) {
        List<Number> numbers = new ArrayList<>(values.size());
        for (Value value: values) {
            if (!(value instanceof NumberValue(Number number))) {
                return new Mixed(values);
            }
            numbers.add(number);
        }
        return new Numbers(numbers);
    }


    private static Homogeneous instants(List<Value> values) {
        List<Instant> instants = new ArrayList<>(values.size());
        for (Value value: values) {
            if (!(value instanceof DateTimeValue(Instant instant))) {
                return new Mixed(values);
            }
            instants.add(instant);
        }
        return new Instants(instants);
    }


    private static Homogeneous series(List<Value> values) {
        Map<Instant, Double> merged = new HashMap<>();
        for (Value value: values) {
            if (!(value instanceof TimeSeriesValue(Map<Instant, Double> series))) {
                return new Mixed(values);
            }
            series.forEach(merged::putIfAbsent);
        }
        return new Series(merged);
    }
}
