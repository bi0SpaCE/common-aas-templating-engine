package eu.bi0space.aas.templating.parser.expression.function.unary;

import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.List;


public abstract class UnaryFunction extends UnconditionalFunction {
    @Override
    protected void validate(List<Value> parameters) {
        if (parameters.size() != 1) {
            doThrow(parameters);
        }
    }
}
