package eu.bi0space.aas.templating.parser.expression.function.aas;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.AASReferenceConstant;
import eu.bi0space.aas.templating.parser.expression.value.Constant;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;

import java.util.List;


public class AASReference extends AASFunction {
    @Override
    protected boolean validate(List<Constant> parameters) {
        return parameters.size() == 1 && parameters.get(0).isAASReference();
    }


    @Override
    protected Constant eval(EvaluationContext context, List<Constant> parameters) {
        AASReferenceConstant aasReferenceConstant = parameters.get(0).asAASReferenceConstant();
        SubmodelElement result = context.reference(aasReferenceConstant.aasContext(), aasReferenceConstant.idShortPath());

        return getAndCast(result, aasReferenceConstant.attributeName());
    }
}
