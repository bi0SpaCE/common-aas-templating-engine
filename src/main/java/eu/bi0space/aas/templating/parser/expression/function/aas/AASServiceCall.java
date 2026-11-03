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
        // StringConstant (NamedArgumentConstant)* AttributePathConstant
        if (parameters.size() < 2 ||
                !parameters.get(0).isString() ||
                !parameters.get(parameters.size() - 1).isAttributePath() ||
                (parameters.size() != 2 && !parameters.subList(1, parameters.size() - 1).stream().allMatch(Value::isNamedArgument))) {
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
                    .map(na -> Map.entry(na.string(), na.constant().toString()))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        }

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
        SubmodelElement targetSubmodelElement;
        if (!attributePath.idShortPath().isEmpty()) {
            // If user tries to access idShortPath of non-list/collection submodel element:
            if (!result.isSubmodelElement() || (!(result.asSubmodelElement() instanceof SubmodelElementCollection) || !(result.asSubmodelElement() instanceof SubmodelElementList))) {
                throw new IllegalStateException("Tried to get attribute of non-SubmodelElement{List,Collection}");
            }
            targetSubmodelElement = retrieve(result.asSubmodelElement(), attributePath.idShortPath());
        }
        else {
            return result;
        }

        return getAndCast(targetSubmodelElement, attributePath.attributeName());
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
