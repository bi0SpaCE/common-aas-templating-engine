package eu.bi0space.aas.templating.parser.expression.function.comparison;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.parser.expression.value.Value;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;


public class Equal extends ComparisonFunction {

    @Override
    protected boolean compare(Value left, Value right) {
        return left.equals(right);
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
