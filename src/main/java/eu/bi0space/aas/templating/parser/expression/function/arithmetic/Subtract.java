package eu.bi0space.aas.templating.parser.expression.function.arithmetic;

import java.util.function.BinaryOperator;


public class Subtract extends ArithmeticFunction {

    @Override
    protected BinaryOperator<Double> getFunction() {
        return (x, y) -> x - y;
    }
}
