package eu.bi0space.aas.templating.parser.expression.function.comparison;

public class Equal extends ComparisonFunction {

    @Override
    protected <T> boolean compare(Comparable<T> left, T right) {
        return left.compareTo(right) == 0;
    }
}
