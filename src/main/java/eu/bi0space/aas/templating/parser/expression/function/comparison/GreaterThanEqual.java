package eu.bi0space.aas.templating.parser.expression.function.comparison;

import eu.bi0space.aas.templating.parser.expression.value.Constant;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.List;


public class GreaterThanEqual extends ComparisonFunction {

    @Override
    protected boolean validate(List<Constant> parameters) {
        return super.validate(parameters) && parameters.stream().allMatch(Value::isNumber);
    }


    @Override
    protected <T> boolean compare(Comparable<T> left, T right) {
        return left.compareTo(right) >= 0;
    }
}
