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
package eu.bi0space.aas.templating.model.expression.function.unary;

import eu.bi0space.aas.templating.model.expression.NumberValue;
import eu.bi0space.aas.templating.model.expression.TemplateExpression;
import eu.bi0space.aas.templating.model.expression.UnaryFunction;
import eu.bi0space.aas.templating.model.expression.Value;
import java.util.List;
import java.util.Objects;


public record NegateNumber(TemplateExpression operand) implements UnaryFunction {

    public NegateNumber {
        Objects.requireNonNull(operand, "operand must not be null");
    }


    @Override
    public String name() {
        return "-";
    }


    @Override
    public Value apply(Value value) {
        if (!(value instanceof NumberValue number)) {
            throw unsupported(List.of(value));
        }
        if (number.isIntegral() && number.value().longValue() != Long.MIN_VALUE) {
            return new NumberValue(-number.value().longValue());
        }
        return new NumberValue(-number.value().doubleValue());
    }
}
