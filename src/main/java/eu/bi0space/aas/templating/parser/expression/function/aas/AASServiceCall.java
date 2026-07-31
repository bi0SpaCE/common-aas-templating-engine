package eu.bi0space.aas.templating.parser.expression.function.aas;

import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;
import eu.bi0space.aas.templating.parser.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.aas.AttributePathTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.Value;
import org.eclipse.digitaltwin.aas4j.v3.model.OperationResult;
import org.eclipse.digitaltwin.aas4j.v3.model.OperationVariable;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultProperty;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;


public class AASServiceCall extends AASFunction {

    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        // StringConstant (NamedArgumentConstant)* AttributePathConstant
        return parameters.size() >= 2 &&
                parameters.get(0).isString() &&
                parameters.get(parameters.size() - 1).isAttributePath() &&
                (parameters.size() == 2 || parameters.subList(1, parameters.size() - 1).stream().allMatch(Value::isNamedArgument));
    }


    @Override
    protected TemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        String identifier = parameters.get(0).asString();
        AttributePathTemplateConstant attributePath = parameters.get(parameters.size() - 1).asAttributePathConstant();
        Map<String, Object> namedArguments = Map.of();
        if (parameters.size() > 2) {
            namedArguments = parameters.subList(1, parameters.size() - 1).stream()
                    .map(Value::asNamedArgumentTemplateConstant)
                    .map(na -> Map.entry(na.string(), na.constant().value()))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        }

        OperationResult result = context.service(identifier, namedArguments);

        List<SubmodelElement> resultingElements = Stream.concat(result.getInoutputArguments().stream(), result.getOutputArguments().stream())
                .map(OperationVariable::getValue)
                .toList();

        SubmodelElement targetSubmodelElement = retrieve(resultingElements, attributePath.idShortPath());

        return getAndCast(targetSubmodelElement, Optional.ofNullable(attributePath.attributeName()).orElse("value"));
    }


    private SubmodelElement retrieve(List<SubmodelElement> resultingElements, IdShortPath idShortPath) {
        // TODO
        return new DefaultProperty.Builder().build();
    }
}
