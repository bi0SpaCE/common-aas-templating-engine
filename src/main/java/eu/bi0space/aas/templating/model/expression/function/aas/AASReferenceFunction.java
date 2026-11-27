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
import eu.bi0space.aas.templating.model.expression.ContextFunction;
import eu.bi0space.aas.templating.model.expression.TemplateExpression;
import eu.bi0space.aas.templating.model.expression.Value;
import java.util.List;
import java.util.Objects;
import org.eclipse.digitaltwin.aas4j.v3.model.Reference;


/**
 * Reference to an element (or one of its attributes) in an AAS context, e.g. {@code ${dpp:Info.Lot#value}}.
 *
 * @param context the context to resolve the path in
 * @param path the path to the element
 */
public record AASReferenceFunction(AasContext context, AttributePath path) implements ContextFunction {

    public AASReferenceFunction {
        Objects.requireNonNull(context, "context must not be null");
        Objects.requireNonNull(path, "path must not be null");
    }


    @Override
    public String name() {
        return context.name().toLowerCase();
    }


    @Override
    public List<TemplateExpression> children() {
        return List.of();
    }


    @Override
    public Value apply(EvaluationContext evaluationContext, List<Value> arguments) throws EnvironmentCommunicationException {
        Reference reference = path.idShortPath().toReference();
        String attribute = path.attributeName();
        try {
            return switch (context) {
                case PROCESS -> evaluationContext.getFromProcess(reference, attribute);
                case BATCH -> evaluationContext.getFromBatch(reference, attribute);
                case DPP -> evaluationContext.getFromDPP(reference, attribute);
                case THIS -> evaluationContext.getFromSelf(reference, attribute);
                case VAR -> throw new UnsupportedOperationException("Not supported yet");
            };
        }
        catch (PersistenceException e) {
            throw new EnvironmentCommunicationException(String.format("Getting reference %s from %s failed.", path.idShortPath(), context), e);
        }
        catch (ResourceNotFoundException | NoSuchFieldException | OutOfScopeException | IllegalAccessException e) {
            throw new MalformedTemplateExpressionException(e);
        }
    }
}
