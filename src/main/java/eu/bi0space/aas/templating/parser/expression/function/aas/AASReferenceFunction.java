package eu.bi0space.aas.templating.parser.expression.function.aas;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.AASReferenceTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;

import java.util.List;


public class AASReferenceFunction extends AASFunction {
    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        return parameters.size() == 2 && parameters.get(0).isString() && parameters.get(1).isAttributePath();
    }


    @Override
    protected TemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        AASReferenceTemplateConstant aasReferenceConstant = parameters.get(0).asAASReferenceConstant();
        SubmodelElement result = context.reference(aasReferenceConstant.aasContext(), aasReferenceConstant.idShortPath());

        return getAndCast(result, aasReferenceConstant.attributeName());
    }
}
