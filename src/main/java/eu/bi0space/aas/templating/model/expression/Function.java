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
import java.util.List;


/**
 * A function in an expression tree. Has a fixed number of arguments.
 */
public sealed interface Function extends TemplateExpression
        permits BinaryFunction, UnaryFunction, VariadicFunction, NullaryFunction, ContextFunction, TernaryFunction {

    /**
     * Name used in error messages, e.g. {@code +} or {@code MAX}.
     *
     * @return the name of this function
     */
    String name();


    /**
     * Creates the exception for arguments this function cannot handle.
     *
     * @param arguments the evaluated arguments
     * @return the exception to throw
     */
    default MalformedTemplateExpressionException unsupported(List<? extends Value> arguments) {
        return new MalformedTemplateExpressionException(String.format("%s does not support arguments %s", name(), arguments));
    }
}
