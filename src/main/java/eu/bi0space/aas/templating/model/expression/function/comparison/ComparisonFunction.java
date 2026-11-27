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

import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.model.expression.TemplateExpression;
import eu.bi0space.aas.templating.model.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.model.expression.value.BooleanValue;
import eu.bi0space.aas.templating.model.expression.value.Value;
import java.util.List;


public abstract class ComparisonFunction extends UnconditionalFunction {

    protected ComparisonFunction(TemplateExpression left, TemplateExpression right) {
        super(List.of(left, right));
    }


    @Override
    public void validate(List<Value> parameters) {
        if (parameters.stream().map(Object::getClass).distinct().count() != 1) {
            doThrow(parameters);
        }
    }


    @Override
    public BooleanValue eval(EvaluationContext context, List<Value> parameters) {
        Value left = parameters.get(0);
        Value right = parameters.get(1);
        return new BooleanValue(compare(left, right));
    }


    protected abstract boolean compare(Value left, Value right);
}
