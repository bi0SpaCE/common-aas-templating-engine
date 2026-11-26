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
package eu.bi0space.aas.templating.model.expression.function.aas;

import de.fraunhofer.iosb.ilt.faaast.service.model.exception.PersistenceException;
import de.fraunhofer.iosb.ilt.faaast.service.model.exception.ResourceNotFoundException;
import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.exception.OutOfScopeException;
import eu.bi0space.aas.templating.model.expression.value.Value;
import eu.bi0space.aas.templating.model.expression.value.internal.aas.AttributePathValue;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;

import java.util.List;


public class AASReferenceFunction extends AASFunction {
    @Override
    public void validate(List<Value> parameters) {
        if (!(parameters.size() == 2 && parameters.get(0).isAasContext() && parameters.get(1).isAttributePath())) {
            doThrow(parameters);
        }
    }


    @Override
    public Value eval(EvaluationContext context, List<Value> parameters) throws EnvironmentCommunicationException {
        AttributePathValue attributePath = parameters.get(1).asAttributePathConstant();

        try {
            return switch (parameters.getFirst().asAasContext()) {
                case PROCESS -> context.getFromProcess(attributePath.idShortPath().toReference(), attributePath.attributeName());
                case BATCH -> context.getFromBatch(attributePath.idShortPath().toReference(), attributePath.attributeName());
                case DPP -> context.getFromDPP(attributePath.idShortPath().toReference(), attributePath.attributeName());
                case THIS -> context.getFromSelf(attributePath.idShortPath().toReference(), attributePath.attributeName());
                default -> throw new UnsupportedOperationException("Not supported yet");
            };
        }
        catch (PersistenceException e) {
            throw new EnvironmentCommunicationException(String.format("Getting reference %s from %s failed.", attributePath.idShortPath(), parameters.get(0).asAasContext()), e);
        }
        catch (ResourceNotFoundException | NoSuchFieldException | OutOfScopeException | IllegalAccessException e) {
            throw new MalformedTemplateExpressionException(e);
        }
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
