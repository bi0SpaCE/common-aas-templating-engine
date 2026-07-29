package eu.bi0space.aas.templating.parser.expression.function.logical;

import java.util.List;


public class Or extends LogicalFunction {
    @Override
    protected Boolean compute(List<Boolean> booleans) {
        return booleans.stream().reduce(false, (x, y) -> x || y);
    }
}
