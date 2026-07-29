package eu.bi0space.aas.templating.parser.expression.function.aas;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.ServiceCallTemplateConstant;
import org.eclipse.digitaltwin.aas4j.v3.model.OperationResult;
import org.eclipse.digitaltwin.aas4j.v3.model.OperationVariable;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultProperty;

import java.util.List;
import java.util.stream.Stream;


public class ServiceCall extends AASFunction {

    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        return parameters.size() == 1 && parameters.get(0).isServiceCall();
    }


    @Override
    protected TemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        ServiceCallTemplateConstant serviceCallConstant = parameters.get(0).asServiceCallConstant();
        OperationResult result = context.service(serviceCallConstant.serviceIdentifier(), serviceCallConstant.namedArgumentList());

        List<SubmodelElement> resultingElements = Stream.concat(result.getInoutputArguments().stream(), result.getOutputArguments().stream())
                .map(OperationVariable::getValue)
                .toList();

        SubmodelElement targetSubmodelElement = retrieve(resultingElements, serviceCallConstant.attributePath());

        return getAndCast(targetSubmodelElement, serviceCallConstant.attributeName());
    }


    private SubmodelElement retrieve(List<SubmodelElement> resultingElements, List<String> idShortPath) {
        // TODO
        return new DefaultProperty.Builder().build();
    }
}
