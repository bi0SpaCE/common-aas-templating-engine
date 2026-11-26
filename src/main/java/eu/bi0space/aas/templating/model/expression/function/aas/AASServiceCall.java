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

import de.fraunhofer.iosb.ilt.faaast.service.model.exception.AmbiguousElementException;
import de.fraunhofer.iosb.ilt.faaast.service.model.exception.ResourceNotFoundException;
import de.fraunhofer.iosb.ilt.faaast.service.util.EnvironmentHelper;
import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.exception.TemplatingEngineException;
import eu.bi0space.aas.templating.model.expression.value.Value;
import eu.bi0space.aas.templating.model.expression.value.aas.SubmodelElementValue;
import eu.bi0space.aas.templating.model.expression.value.internal.aas.AttributePathValue;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.annotation.Nonnull;
import org.eclipse.digitaltwin.aas4j.v3.model.Reference;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;


public class AASServiceCall extends AASFunction {

    @Override
    public void validate(List<Value> parameters) {
        // StringConstant (NamedArgumentConstant)* (AttributePathConstant)
        int namedArgumentsEnd = parameters.size();

        if (namedArgumentsEnd > 1) {
            Value last = parameters.get(namedArgumentsEnd - 1);
            if (last.isString() || last.isAttributePath()) {
                namedArgumentsEnd--;
            }
        }

        if (parameters.isEmpty() ||
                !parameters.getFirst().isString() ||
                !parameters.subList(1, namedArgumentsEnd)
                        .stream()
                        .allMatch(Value::isNamedArgument)) {
            doThrow(parameters);
        }
    }


    @Override
    public Value eval(EvaluationContext context, List<Value> parameters) throws EnvironmentCommunicationException {
        String identifier = parameters.getFirst().asString();
        Map<String, String> namedArguments = getNamedArguments(parameters);
        Value result;
        try {
            result = context.invoke(identifier, namedArguments);
        }
        catch (ResourceNotFoundException | AmbiguousElementException e) {
            throw new EnvironmentCommunicationException(String.format("AAS service call to %s with arguments %s failed.", identifier, namedArguments), e);
        }
        catch (TemplatingEngineException e) {
            throw new RuntimeException(e);
        }

        if (result.isSubmodelElement() && hasAttributePath(parameters)) {
            return retrieve(result.asSubmodelElement(), parameters.getLast().asAttributePathConstant());
        }
        return result;
    }


    private @Nonnull Map<String, String> getNamedArguments(List<Value> parameters) {
        return parameters.stream()
                .filter(Value::isNamedArgument)
                .map(Value::asNamedArgumentValue)
                .map(val -> Map.entry(val.string(), val.constant().value().toString()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }


    private boolean hasAttributePath(List<Value> parameters) {
        return parameters.size() > 1 && (parameters.getLast().isAttributePath() || parameters.getLast().isString());
    }


    private Value retrieve(SubmodelElement resultingElements, AttributePathValue attributePathValue) {
        Reference accessor = attributePathValue.idShortPath().toReference();
        try {
            var retrieved = new SubmodelElementValue((SubmodelElement) EnvironmentHelper.resolve(accessor, resultingElements));
            if (attributePathValue.attributeName() != null) {
                return getAndCast(retrieved.asSubmodelElement(), attributePathValue.attributeName());
            }
            return retrieved;
        }
        catch (ResourceNotFoundException e) {
            throw new MalformedTemplateExpressionException(String.format("Could not find idShortPath %s", attributePathValue.idShortPath()), e);
        }
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
