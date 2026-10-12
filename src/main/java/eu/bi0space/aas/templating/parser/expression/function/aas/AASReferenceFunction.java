package eu.bi0space.aas.templating.parser.expression.function.aas;

import eu.bi0space.aas.templating.parser.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.Value;
import eu.bi0space.aas.templating.parser.expression.value.aas.AttributePathValue;
import org.eclipse.digitaltwin.aas4j.v3.model.Referable;

import java.util.List;


public class AASReferenceFunction extends AASFunction {
    @Override
    protected void validate(List<Value> parameters) {
        if (!(parameters.size() == 2 && parameters.get(0).isAasContext() && parameters.get(1).isAttributePath())) {
            doThrow(parameters);
        }
    }


    @Override
    protected Value eval(EvaluationContext context, List<Value> parameters) {
        AttributePathValue attributePath = parameters.get(1).asAttributePathConstant();

        Referable referable = switch (parameters.get(0).asAasContext()) {
            case PROCESS -> context.getFromProcess(attributePath.idShortPath().toReference());
            case BATCH -> context.getFromBatch(attributePath.idShortPath().toReference());
            default -> throw new UnsupportedOperationException("Not supported yet");
        };

        // Reflection voodoo will extract the concrete value out of the referable
        return getAndCast(referable, attributePath.attributeName());
    }
}
