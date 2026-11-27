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

import eu.bi0space.aas.templating.model.expression.TemplateExpression;
import java.util.Objects;
import java.util.OptionalLong;


public record Multiply(TemplateExpression left, TemplateExpression right) implements ArithmeticFunction {

    public Multiply {
        Objects.requireNonNull(left, "left must not be null");
        Objects.requireNonNull(right, "right must not be null");
    }


    @Override
    public String name() {
        return "*";
    }


    @Override
    public OptionalLong computeExact(long left, long right) {
        try {
            return OptionalLong.of(Math.multiplyExact(left, right));
        }
        catch (ArithmeticException e) {
            return OptionalLong.empty();
        }
    }


    @Override
    public double compute(double left, double right) {
        return left * right;
    }
}
