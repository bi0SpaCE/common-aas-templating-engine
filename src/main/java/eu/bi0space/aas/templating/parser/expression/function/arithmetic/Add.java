package eu.bi0space.aas.templating.parser.expression.function.arithmetic;

import java.util.List;


public class Add extends ArithmeticFunction {

    @Override
    protected Double compute(List<Double> numbers) {
        return numbers.stream().reduce(Double::sum).orElseThrow();
    }
}
