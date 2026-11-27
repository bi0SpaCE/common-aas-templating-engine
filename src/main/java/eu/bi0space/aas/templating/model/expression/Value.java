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

import java.util.List;


/**
 * Result of evaluating an expression. The set of value types is closed, so functions can pattern match on them.
 */
public sealed interface Value extends TemplateExpression
        permits BooleanValue, DateTimeValue, NumberValue, OtherValue, StringValue, SubmodelElementValue, TimeSeriesValue {

    /**
     * The plain Java representation of this value.
     *
     * @return the wrapped value
     */
    Object value();


    @Override
    default List<TemplateExpression> children() {
        return List.of();
    }
}
