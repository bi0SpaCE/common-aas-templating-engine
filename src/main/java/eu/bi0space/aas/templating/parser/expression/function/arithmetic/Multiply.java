package eu.bi0space.aas.templating.parser.expression.function.arithmetic;

import eu.bi0space.aas.templating.parser.Visitor;

import java.util.function.BinaryOperator;


public class Multiply extends ArithmeticFunction {

    @Override
    protected BinaryOperator<Double> getFunction() {
        return (x, y) -> x * y;
    }


    @Override
    public void accept(Visitor v) {
        v.visit(this);
    }
}
