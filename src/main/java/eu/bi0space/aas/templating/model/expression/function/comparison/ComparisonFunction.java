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
package eu.bi0space.aas.templating.model.expression.function.comparison;

import eu.bi0space.aas.templating.model.expression.BinaryFunction;
import eu.bi0space.aas.templating.model.expression.BooleanValue;
import eu.bi0space.aas.templating.model.expression.DateTimeValue;
import eu.bi0space.aas.templating.model.expression.NumberValue;
import eu.bi0space.aas.templating.model.expression.Value;
import eu.bi0space.aas.templating.model.expression.Values.Pair;
import java.time.Instant;
import java.util.List;


/**
 * Orders two numbers or two date times.
 */
public interface ComparisonFunction extends BinaryFunction {

    /**
     * Tests the result of comparing left to right.
     *
     * @param comparison negative, zero or positive as left is less than, equal to or greater than right
     * @return the result of this comparison
     */
    boolean test(int comparison);


    @Override
    default Value apply(Value left, Value right) {
        return switch (new Pair(left, right)) {
            case Pair(NumberValue(Number l), NumberValue(Number r)) -> new BooleanValue(test(Double.compare(l.doubleValue(), r.doubleValue())));
            case Pair(DateTimeValue(Instant l), DateTimeValue(Instant r)) -> new BooleanValue(test(l.compareTo(r)));
            default -> throw unsupported(List.of(left, right));
        };
    }
}
