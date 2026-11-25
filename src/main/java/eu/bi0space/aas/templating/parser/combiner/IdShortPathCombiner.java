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
package eu.bi0space.aas.templating.parser.combiner;

import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;
import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.model.expression.value.Value;
import eu.bi0space.aas.templating.model.expression.value.internal.aas.IdShortPathValue;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;

import java.util.List;


public class IdShortPathCombiner extends CombinerFunction {
    @Override
    public void validate(List<Value> parameters) {
        // Allow index
        if (!parameters.stream().allMatch(v -> v.isString() || (v.isNumber() && v.asNumber().intValue() == v.asNumber().doubleValue()))) {
            doThrow(parameters);
        }
    }


    @Override
    public Value eval(EvaluationContext context, List<Value> parameters) {
        IdShortPath.Builder builder = IdShortPath.builder();
        parameters.forEach(param -> {
            if (param.isNumber()) {
                builder.index(param.asNumber().intValue());
            }
            else {
                builder.idShort(param.asString());
            }
        });
        return new IdShortPathValue(builder.build());
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
