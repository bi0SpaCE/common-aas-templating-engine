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
import eu.bi0space.aas.templating.model.expression.NumberValue;
import eu.bi0space.aas.templating.model.expression.TemplateExpression;
import eu.bi0space.aas.templating.model.expression.Value;
import java.util.List;
import java.util.Objects;
import java.util.OptionalInt;


/**
 * Equality of two values of the same type.
 */
public record Equal(TemplateExpression left, TemplateExpression right) implements BinaryFunction {

    public Equal {
        Objects.requireNonNull(left, "left must not be null");
        Objects.requireNonNull(right, "right must not be null");
    }


    @Override
    public String name() {
        return "=";
    }


    @Override
    public Value apply(Value left, Value right) {
        if (left instanceof NumberValue l && right instanceof NumberValue r) {
            return new BooleanValue(NumberValue.compare(l, r).equals(OptionalInt.of(0)));
        }
        if (left.getClass() != right.getClass()) {
            throw unsupported(List.of(left, right));
        }
        return new BooleanValue(left.equals(right));
    }
}
