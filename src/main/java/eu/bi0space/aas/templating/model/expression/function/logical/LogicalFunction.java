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
package eu.bi0space.aas.templating.model.expression.function.logical;

import eu.bi0space.aas.templating.model.expression.BooleanValue;
import eu.bi0space.aas.templating.model.expression.Value;
import eu.bi0space.aas.templating.model.expression.VariadicFunction;
import java.util.List;


/**
 * Combines booleans. The evaluator stops at the first argument equal to {@link #decisive()}.
 */
public interface LogicalFunction extends VariadicFunction {

    /**
     * The value that decides the result on its own: {@code false} for and, {@code true} for or.
     *
     * @return the decisive value
     */
    boolean decisive();


    @Override
    default Value apply(List<Value> arguments) {
        for (Value argument: arguments) {
            if (!(argument instanceof BooleanValue(Boolean b))) {
                throw unsupported(arguments);
            }
            if (b == decisive()) {
                return argument;
            }
        }
        return new BooleanValue(!decisive());
    }
}
