package eu.bi0space.aas.templating.parser.expression.function.aas;

import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;
import de.fraunhofer.iosb.ilt.faaast.service.model.exception.AmbiguousElementException;
import de.fraunhofer.iosb.ilt.faaast.service.model.exception.ResourceNotFoundException;
import de.fraunhofer.iosb.ilt.faaast.service.util.EnvironmentHelper;
import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.exception.TemplatingEngineException;
import eu.bi0space.aas.templating.parser.expression.value.Value;
import eu.bi0space.aas.templating.parser.expression.value.aas.AttributePathValue;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElementCollection;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElementList;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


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
                !parameters.get(0).isString() ||
                !parameters.subList(1, namedArgumentsEnd)
                        .stream()
                        .allMatch(Value::isNamedArgument)) {
            doThrow(parameters);
        }
    }

    @Override
    public Value eval(EvaluationContext context, List<Value> parameters) throws EnvironmentCommunicationException {
        String identifier = parameters.get(0).asString();
        AttributePathValue attributePath = parameters.get(parameters.size() - 1).asAttributePathConstant();
        Map<String, String> namedArguments = Map.of();
        if (parameters.size() > 2) {
            namedArguments = parameters.subList(1, parameters.size() - 1).stream()
                    .map(Value::asNamedArgumentValue)
                    .map(na -> Map.entry(na.string(), na.constant().value().toString()))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        }
        try {
            Value result = context.invoke(identifier, namedArguments);
            return result;
        }
        catch (ResourceNotFoundException | AmbiguousElementException e) {
            throw new EnvironmentCommunicationException(String.format("AAS service call to %s with arguments %s failed.", identifier, namedArguments), e);
        }
        catch (TemplatingEngineException e) {
            throw new RuntimeException(e);
        }
    }

    private SubmodelElement retrieve(SubmodelElement resultingElements, IdShortPath idShortPath) {
        try {
            return (SubmodelElement) EnvironmentHelper.resolve(idShortPath.toReference(), resultingElements);
        }
        catch (ResourceNotFoundException e) {
            throw new MalformedTemplateExpressionException(String.format("Could not find reference %s", idShortPath), e);
        }
    }

    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
