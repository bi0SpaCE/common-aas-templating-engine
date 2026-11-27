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

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import java.util.List;


public interface TemplateExpression {

    /**
     * Accept a visitor.
     *
     * @param v the visitor
     * @param <T> visitor return type
     * @return dynamic return value of the visitor
     * @throws EnvironmentCommunicationException If communication with the environment (e.g., AAS context) fails.
     */
    <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException;


    /**
     * The direct sub-expressions of this expression, in source order.
     *
     * @return the sub-expressions, empty for leaves
     */
    List<TemplateExpression> children();

}
