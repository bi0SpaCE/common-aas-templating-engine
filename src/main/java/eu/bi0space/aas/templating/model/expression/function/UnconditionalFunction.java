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
package eu.bi0space.aas.templating.model.expression.function;

import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.model.expression.TemplateExpression;
import eu.bi0space.aas.templating.model.expression.value.Value;

import java.util.List;


/**
 * Unconditional meaning all parameters can be evaluated before the actual function is called, because they are needed
 * either way.
 */
public abstract class UnconditionalFunction extends Function {

    protected UnconditionalFunction(List<? extends TemplateExpression> arguments) {
        super(arguments);
    }


    protected void doThrow(List<Value> parameters) throws MalformedTemplateExpressionException {
        throw new MalformedTemplateExpressionException(String.format("%s does not support parameters %s", this.getClass().getSimpleName(), parameters));
    }


    public abstract void validate(List<Value> parameters) throws MalformedTemplateExpressionException;


    public abstract Value eval(EvaluationContext context, List<Value> parameters) throws EnvironmentCommunicationException;

}
