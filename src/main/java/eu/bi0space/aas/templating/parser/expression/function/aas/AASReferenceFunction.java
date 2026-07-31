package eu.bi0space.aas.templating.parser.expression.function.aas;

import eu.bi0space.aas.templating.parser.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.aas.AttributePathTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;

import java.util.List;
import java.util.Optional;


public class AASReferenceFunction extends AASFunction {
    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        return parameters.size() == 2 && parameters.get(0).isString() && parameters.get(1).isAttributePath();
    }


    @Override
    protected TemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        String stringContext = parameters.get(0).asString();
        AttributePathTemplateConstant attributePath = parameters.get(1).asAttributePathConstant();
        SubmodelElement result = context.reference(stringContext, attributePath.idShortPath());

        // TODO where to put default of attribute name?
        return getAndCast(result, Optional.ofNullable(attributePath.attributeName()).orElse("value"));
    }
}
