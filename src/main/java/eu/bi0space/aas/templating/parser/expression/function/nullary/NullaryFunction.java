package eu.bi0space.aas.templating.parser.expression.function.nullary;

import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.List;


public abstract class NullaryFunction extends UnconditionalFunction {

    @Override
    protected void validate(List<Value> parameters) {
        if (!parameters.isEmpty()) {
            doThrow(parameters);
        }
    }
}
