package eu.bi0space.aas.templating.parser.expression.function.comparison;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.BooleanConstant;
import eu.bi0space.aas.templating.parser.expression.value.Constant;
import eu.bi0space.aas.templating.parser.expression.value.NumberConstant;

import java.util.List;


public abstract class ComparisonFunction extends UnconditionalFunction {

    @Override
    protected boolean validate(List<Constant> parameters) {
        return parameters.stream().map(Object::getClass).distinct().count() == 1 && parameters.size() == 2;
    }


    @Override
    protected BooleanConstant eval(EvaluationContext context, List<Constant> parameters) {
        NumberConstant left = parameters.get(0).asNumberConstant();
        NumberConstant right = parameters.get(1).asNumberConstant();
        return new BooleanConstant(compare(left.value().doubleValue(), right.value().doubleValue()));
    }


    protected abstract <T> boolean compare(Comparable<T> left, T right);
}
