package eu.bi0space.aas.templating.parser.expression.function.comparison;

import eu.bi0space.aas.templating.parser.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.BooleanTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;

import java.util.List;


public abstract class ComparisonFunction extends UnconditionalFunction {

    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        return parameters.stream().map(Object::getClass).distinct().count() == 1 && parameters.size() == 2;
    }


    @Override
    protected BooleanTemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        TemplateConstant left = parameters.get(0);
        TemplateConstant right = parameters.get(1);
        return new BooleanTemplateConstant(compare(left, right));
    }


    protected abstract boolean compare(TemplateConstant left, TemplateConstant right);
}
