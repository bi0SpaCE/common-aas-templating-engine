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
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import org.eclipse.digitaltwin.aas4j.v3.model.Reference;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;


/**
 * Call of a registered service, e.g. {@code ${service:weather(city='Berlin'):Weather.Temperature}}.
 */
public class AASServiceCall extends AASFunction {
    private final String name;
    private final List<NamedArgument> arguments;
    private final @Nullable AttributePath path;

    public AASServiceCall(String name, List<NamedArgument> arguments, @Nullable AttributePath path) {
        super(arguments.stream().map(NamedArgument::value).toList());
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.arguments = List.copyOf(arguments);
        this.path = path;
    }


    public String getName() {
        return name;
    }


    public List<NamedArgument> getArguments() {
        return arguments;
    }


    public @Nullable AttributePath getPath() {
        return path;
    }


    @Override
    public void validate(List<Value> parameters) {
        // Shape is fixed by the constructor; argument values may be of any type.
    }


    @Override
    public Value eval(EvaluationContext context, List<Value> argumentValues) throws EnvironmentCommunicationException {
        Map<String, String> namedArguments = IntStream.range(0, arguments.size())
                .boxed()
                .collect(Collectors.toMap(i -> arguments.get(i).name(), i -> argumentValues.get(i).value().toString()));
        Value result;
        try {
            result = context.invoke(name, namedArguments);
        }
        catch (ResourceNotFoundException | AmbiguousElementException e) {
            throw new EnvironmentCommunicationException(String.format("AAS service call to %s with arguments %s failed.", name, namedArguments), e);
        }
        catch (TemplatingEngineException e) {
            throw new RuntimeException(e);
        }

        if (path != null && result.isSubmodelElement()) {
            return retrieve(result.asSubmodelElement(), path);
        }
        return result;
    }


    private Value retrieve(SubmodelElement resultingElement, AttributePath attributePath) {
        Reference accessor = attributePath.idShortPath().toReference();
        try {
            var retrieved = new SubmodelElementValue((SubmodelElement) EnvironmentHelper.resolve(accessor, resultingElement));
            if (attributePath.attributeName() != null) {
                return getAndCast(retrieved.asSubmodelElement(), attributePath.attributeName());
            }
            return retrieved;
        }
        catch (ResourceNotFoundException e) {
            throw new MalformedTemplateExpressionException(String.format("Could not find idShortPath %s", attributePath.idShortPath()), e);
        }
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
