package eu.bi0space.aas.templating.parser.expression.function.unary;

import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.List;


public abstract class UnaryFunction extends UnconditionalFunction {
    @Override
    protected boolean validate(List<Value> parameters) {
        return parameters.size() == 1;
    }
}
