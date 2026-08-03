package eu.bi0space.aas.templating.parser.expression.function.aas;

import eu.bi0space.aas.templating.parser.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.Value;
import eu.bi0space.aas.templating.parser.expression.value.aas.AttributePathValue;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;

import java.util.List;


public class AASReferenceFunction extends AASFunction {
    @Override
    protected boolean validate(List<Value> parameters) {
        return parameters.size() == 2 && parameters.get(0).isString() && parameters.get(1).isAttributePath();
    }


    @Override
    protected Value eval(EvaluationContext context, List<Value> parameters) {
        String aasContext = parameters.get(0).asString();
        AttributePathValue attributePath = parameters.get(1).asAttributePathConstant();

        SubmodelElement result = context.reference(aasContext, attributePath.idShortPath());

        return getAndCast(result, attributePath.attributeName());
    }
}
