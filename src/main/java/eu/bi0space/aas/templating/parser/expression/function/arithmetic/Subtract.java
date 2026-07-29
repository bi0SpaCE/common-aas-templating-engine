package eu.bi0space.aas.templating.parser.expression.function.arithmetic;

import java.util.List;


public class Subtract extends ArithmeticFunction {

    @Override
    protected Double compute(List<Double> numbers) {
        return numbers.stream().reduce((x, y) -> x - y).orElseThrow();
    }
}
