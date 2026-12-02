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
package eu.bi0space.aas.templating.model.expression.function.arithmetic;

import eu.bi0space.aas.templating.model.expression.BinaryFunction;
import eu.bi0space.aas.templating.model.expression.NumberValue;
import eu.bi0space.aas.templating.model.expression.Value;
import eu.bi0space.aas.templating.model.expression.Values.Pair;
import java.util.List;
import java.util.OptionalLong;


/**
 * Binary function on two numbers. Integers stay integers as long as the result is exact.
 */
public interface ArithmeticFunction extends BinaryFunction {

    double compute(double left, double right);


    /**
     * Computes the result for two integers.
     *
     * @param left the left operand
     * @param right the right operand
     * @return the result, or empty if it is no exact integer
     */
    default OptionalLong computeExact(long left, long right) {
        return OptionalLong.empty();
    }


    @Override
    default Value apply(Value left, Value right) {
        if (!(new Pair(left, right) instanceof Pair(NumberValue l, NumberValue r))) {
            throw unsupported(List.of(left, right));
        }
        if (l.isIntegral() && r.isIntegral()) {
            OptionalLong exact = computeExact(l.value().longValue(), r.value().longValue());
            if (exact.isPresent()) {
                return new NumberValue(exact.getAsLong());
            }
        }
        return new NumberValue(compute(l.value().doubleValue(), r.value().doubleValue()));
    }
}
