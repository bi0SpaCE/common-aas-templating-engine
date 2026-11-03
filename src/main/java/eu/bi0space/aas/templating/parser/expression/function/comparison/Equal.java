package eu.bi0space.aas.templating.parser.expression.function.comparison;

import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import eu.bi0space.aas.templating.parser.expression.value.Value;


public class Equal extends ComparisonFunction {

    @Override
    protected boolean compare(Value left, Value right) {
        return left.equals(right);
    }


    @Override
    public void accept(TemplateExpressionVisitor v) {
        v.visit(this);
    }
}
