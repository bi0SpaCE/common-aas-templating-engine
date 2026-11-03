package eu.bi0space.aas.templating.parser.expression.function.logical;

import eu.bi0space.aas.templating.parser.Visitor;

import java.util.List;


public class And extends LogicalFunction {
    @Override
    protected Boolean compute(List<Boolean> booleans) {
        return booleans.stream().reduce(true, (x, y) -> x && y);
    }


    @Override
    public void accept(Visitor v) {
        v.visit(this);
    }
}
