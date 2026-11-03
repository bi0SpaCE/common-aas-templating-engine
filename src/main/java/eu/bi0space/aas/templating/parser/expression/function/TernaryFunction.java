package eu.bi0space.aas.templating.parser.expression.function;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import eu.bi0space.aas.templating.parser.expression.TemplateExpression;


public class TernaryFunction extends Function {

    public TemplateExpression getCondition() {
        return getParameters().get(0);
    }


    public TemplateExpression getFirstOption() {
        return getParameters().get(1);
    }


    public TemplateExpression getSecondOption() {
        return getParameters().get(2);
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
