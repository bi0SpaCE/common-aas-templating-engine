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

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.model.expression.TemplateExpression;
import eu.bi0space.aas.templating.model.expression.value.Value;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import java.util.List;


public class GreaterThanEqual extends ComparisonFunction {

    public GreaterThanEqual(TemplateExpression left, TemplateExpression right) {
        super(left, right);
    }


    @Override
    public void validate(List<Value> parameters) {
        super.validate(parameters);
        if ((!parameters.stream().allMatch(Value::isNumber) && !parameters.stream().allMatch(Value::isInstant))) {
            doThrow(parameters);
        }
    }


    @Override
    protected boolean compare(Value left, Value right) {
        if (left.isNumber()) {
            return left.asNumber().doubleValue() >= right.asNumber().doubleValue();
        }
        else {
            return left.asInstant().isAfter(right.asInstant()) || left.asInstant().equals(right.asInstant());
        }
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
