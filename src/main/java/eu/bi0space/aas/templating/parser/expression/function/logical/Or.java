package eu.bi0space.aas.templating.parser.expression.function.logical;

import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;

import java.util.List;


public class Or extends LogicalFunction {
    @Override
    protected Boolean compute(List<Boolean> booleans) {
        return booleans.subList(1, booleans.size()).stream()
                .reduce(booleans.get(0), (x, y) -> x || y);
    }


    @Override
    public void accept(TemplateExpressionVisitor v) {
        v.visit(this);
    }
}
