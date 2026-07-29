package eu.bi0space.aas.templating.parser.expression.function.comparison;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.BooleanTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.NumberTemplateConstant;

import java.util.List;


public abstract class ComparisonFunction extends UnconditionalFunction {

    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        return parameters.stream().map(Object::getClass).distinct().count() == 1 && parameters.size() == 2;
    }


    @Override
    protected BooleanTemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        NumberTemplateConstant left = parameters.get(0).asNumberConstant();
        NumberTemplateConstant right = parameters.get(1).asNumberConstant();
        return new BooleanTemplateConstant(compare(left.value().doubleValue(), right.value().doubleValue()));
    }


    protected abstract <T> boolean compare(Comparable<T> left, T right);
}
