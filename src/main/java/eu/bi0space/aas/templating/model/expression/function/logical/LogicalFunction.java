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
import java.util.ArrayList;
import java.util.List;


/**
 * Combines booleans.
 */
public interface LogicalFunction extends VariadicFunction {

    boolean compute(List<Boolean> booleans);


    @Override
    default Value apply(List<Value> arguments) {
        List<Boolean> booleans = new ArrayList<>(arguments.size());
        for (Value argument: arguments) {
            if (!(argument instanceof BooleanValue(Boolean b))) {
                throw unsupported(arguments);
            }
            booleans.add(b);
        }
        return new BooleanValue(compute(booleans));
    }
}
