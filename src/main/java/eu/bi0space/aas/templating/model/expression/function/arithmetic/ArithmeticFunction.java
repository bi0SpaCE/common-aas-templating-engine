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


/**
 * Binary function on two numbers.
 */
public interface ArithmeticFunction extends BinaryFunction {

    double compute(double left, double right);


    @Override
    default Value apply(Value left, Value right) {
        if (new Pair(left, right) instanceof Pair(NumberValue(Number l), NumberValue(Number r))) {
            return new NumberValue(compute(l.doubleValue(), r.doubleValue()));
        }
        throw unsupported(java.util.List.of(left, right));
    }
}
