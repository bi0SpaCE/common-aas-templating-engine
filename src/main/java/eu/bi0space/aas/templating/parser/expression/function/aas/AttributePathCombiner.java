package eu.bi0space.aas.templating.parser.expression.function.aas;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.AttributePathTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;

import java.util.List;


public class AttributePathCombiner extends UnconditionalFunction {
    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        // IdShortPath AttributeName
        return !parameters.isEmpty() &&
                parameters.get(0).isIdShortPath() &&
                (parameters.size() == 1 || parameters.size() == 2 && parameters.get(1).isString());
    }


    @Override
    protected TemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        return new AttributePathTemplateConstant(parameters.get(0).asIdShortPathConstant().value(), parameters.get(1).asStringConstant().value());
    }
}
