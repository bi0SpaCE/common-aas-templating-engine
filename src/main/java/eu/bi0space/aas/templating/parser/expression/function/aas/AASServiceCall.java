package eu.bi0space.aas.templating.parser.expression.function.aas;

import de.fraunhofer.iosb.ilt.faaast.service.model.exception.AmbiguousElementException;
import de.fraunhofer.iosb.ilt.faaast.service.model.exception.ResourceNotFoundException;
import de.fraunhofer.iosb.ilt.faaast.service.util.EnvironmentHelper;
import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.exception.TemplatingEngineException;
import eu.bi0space.aas.templating.parser.expression.value.Value;
import eu.bi0space.aas.templating.parser.expression.value.aas.AttributePathValue;
import eu.bi0space.aas.templating.parser.expression.value.aas.SubmodelElementValue;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.annotation.Nonnull;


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
        if (parameters.size() < 2) {
            return Map.of();
        }
        int lastIndex = hasAttributePath(parameters) ? parameters.size() + 1 : parameters.size();

        if (lastIndex == 0) {
            return Map.of();
        }
        return parameters.subList(1, lastIndex).stream()
                .map(Value::asNamedArgumentValue)
                .map(na -> Map.entry(na.string(), na.constant().value().toString()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

    }

    private boolean hasAttributePath(List<Value> parameters) {
        return parameters.size() > 1 && (parameters.getLast().isAttributePath() || parameters.getLast().isString());
    }

    private Value retrieve(SubmodelElement resultingElements, AttributePathValue attributePathValue) {
        try {
            var retrieved = new SubmodelElementValue((SubmodelElement) EnvironmentHelper.resolve(attributePathValue.idShortPath().toReference(), resultingElements));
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
