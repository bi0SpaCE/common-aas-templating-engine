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

import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;
import de.fraunhofer.iosb.ilt.faaast.service.model.exception.AmbiguousElementException;
import de.fraunhofer.iosb.ilt.faaast.service.model.exception.ResourceNotFoundException;
import de.fraunhofer.iosb.ilt.faaast.service.util.EnvironmentHelper;
import eu.bi0space.aas.templating.context.AttributeReader;
import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.exception.TemplatingEngineException;
import eu.bi0space.aas.templating.model.expression.ContextFunction;
import eu.bi0space.aas.templating.model.expression.SubmodelElementValue;
import eu.bi0space.aas.templating.model.expression.TemplateExpression;
import eu.bi0space.aas.templating.model.expression.TimeSeriesValue;
import eu.bi0space.aas.templating.model.expression.Value;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElementCollection;


/**
 * Call of a registered service, e.g. {@code ${service:weather(city='Berlin'):Weather.Temperature}}.
 *
 * @param name the name of the service
 * @param arguments the arguments, evaluated as {@link #children()}
 * @param path the path into the result, or {@code null} for the whole result
 */
public record AASServiceCall(String name, List<NamedArgument> arguments, AttributePath path) implements ContextFunction {

    public AASServiceCall {
        Objects.requireNonNull(name, "name must not be null");
        arguments = List.copyOf(arguments);
        Set<String> names = new HashSet<>();
        for (NamedArgument argument: arguments) {
            if (!names.add(argument.name())) {
                throw new MalformedTemplateExpressionException(String.format("Duplicate argument %s in call of %s", argument.name(), name));
            }
        }
    }


    @Override
    public List<TemplateExpression> children() {
        return arguments.stream().map(NamedArgument::value).toList();
    }


    @Override
    public Value apply(EvaluationContext context, List<Value> argumentValues) throws EnvironmentCommunicationException {
        Map<String, Value> namedArguments = new LinkedHashMap<>();
        for (int i = 0; i < arguments.size(); i++) {
            namedArguments.put(arguments.get(i).name(), argumentValues.get(i));
        }
        Value result;
        try {
            result = context.invoke(name, namedArguments);
        }
        catch (ResourceNotFoundException | AmbiguousElementException e) {
            throw new EnvironmentCommunicationException(String.format("AAS service call to %s with arguments %s failed.", name, namedArguments), e);
        }
        catch (TemplatingEngineException e) {
            throw new MalformedTemplateExpressionException(String.format("AAS service call to %s failed: %s", name, e.getMessage()), e);
        }
        if (path == null) {
            return result;
        }
        return switch (result) {
            case SubmodelElementValue(SubmodelElementCollection element) -> retrieve(element);
            case TimeSeriesValue series -> retrieve(series.toSubmodelElement());
            default -> throw new MalformedTemplateExpressionException(
                    String.format("Cannot apply path %s to result of %s: %s", path.idShortPath(), name, result));
        };
    }


    private Value retrieve(SubmodelElement resultingElement) {
        SubmodelElement retrieved;
        IdShortPath idShortPath = path.idShortPath();
        try {
            // If the evaluation context wrapped an array of OperationVariables into a collection, we need to index that.
            if (resultingElement instanceof SubmodelElementCollection && !Objects.equals(resultingElement.getIdShort(), idShortPath.getElements().getFirst())) {
                idShortPath = IdShortPath.combine(IdShortPath.parse(resultingElement.getIdShort()), idShortPath);
            }
            retrieved = (SubmodelElement) EnvironmentHelper.resolve(idShortPath.toReference(), resultingElement);
        }
        catch (ResourceNotFoundException e) {
            throw new MalformedTemplateExpressionException(String.format("Could not find idShortPath %s", idShortPath), e);
        }
        if (path.attributeName() == null) {
            return new SubmodelElementValue(retrieved);
        }
        try {
            return AttributeReader.read(retrieved, path.attributeName());
        }
        catch (IllegalAccessException | NoSuchFieldException e) {
            throw new MalformedTemplateExpressionException(String.format("Could not get field %s from %s", path.attributeName(), retrieved.getIdShort()), e);
        }
    }
}
