package eu.bi0space.aas.templating.parser.expression.function.aas;

import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;
import de.fraunhofer.iosb.ilt.faaast.service.model.exception.ResourceNotFoundException;
import de.fraunhofer.iosb.ilt.faaast.service.util.EnvironmentHelper;
import eu.bi0space.aas.templating.parser.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.Value;
import eu.bi0space.aas.templating.parser.expression.value.aas.AttributePathValue;
import org.eclipse.digitaltwin.aas4j.v3.model.OperationResult;
import org.eclipse.digitaltwin.aas4j.v3.model.OperationVariable;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultSubmodelElementCollection;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;


public class AASServiceCall extends AASFunction {

    @Override
    protected void validate(List<Value> parameters) {
        // StringConstant (NamedArgumentConstant)* AttributePathConstant
        if (parameters.size() < 2 ||
                !parameters.get(0).isString() ||
                !parameters.get(parameters.size() - 1).isAttributePath() ||
                (parameters.size() != 2 && !parameters.subList(1, parameters.size() - 1).stream().allMatch(Value::isNamedArgument))) {
            doThrow(parameters);
        }
    }


    @Override
    protected Value eval(EvaluationContext context, List<Value> parameters) {
        String identifier = parameters.get(0).asString();
        AttributePathValue attributePath = parameters.get(parameters.size() - 1).asAttributePathConstant();
        Map<String, Object> namedArguments = Map.of();
        if (parameters.size() > 2) {
            namedArguments = parameters.subList(1, parameters.size() - 1).stream()
                    .map(Value::asNamedArgumentValue)
                    .map(na -> Map.entry(na.string(), na.constant().value()))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        }

        OperationResult result = context.callService(identifier, namedArguments);

        List<SubmodelElement> resultingElements = Stream.concat(result.getInoutputArguments().stream(), result.getOutputArguments().stream())
                .map(OperationVariable::getValue)
                .toList();

        SubmodelElement targetSubmodelElement = retrieve(resultingElements, attributePath.idShortPath());

        return getAndCast(targetSubmodelElement, attributePath.attributeName());
    }


    private SubmodelElement retrieve(List<SubmodelElement> resultingElements, IdShortPath idShortPath) {
        try {
            return (SubmodelElement) EnvironmentHelper.resolve(idShortPath.toReference(), new DefaultSubmodelElementCollection.Builder().value(resultingElements).build());
        }
        catch (ResourceNotFoundException e) {
            throw new IllegalArgumentException(String.format("Could not find reference \"%s\"", idShortPath), e);
        }
    }
}
