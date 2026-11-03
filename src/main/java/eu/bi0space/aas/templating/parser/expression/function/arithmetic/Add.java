package eu.bi0space.aas.templating.parser.expression.function.arithmetic;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;

import java.util.function.BinaryOperator;


public class Add extends ArithmeticFunction {

    @Override
    protected BinaryOperator<Double> getFunction() {
        return Double::sum;
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
