package eu.bi0space.aas.templating.parser.expression.function.logical;

import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.BooleanValue;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.List;


public abstract class LogicalFunction extends UnconditionalFunction {
    @Override
    protected void validate(List<Value> parameters) {
        if (!parameters.stream().allMatch(Value::isBoolean)) {
            doThrow(parameters);
        }
    }


    @Override
    protected Value eval(EvaluationContext context, List<Value> parameters) {
        List<Boolean> booleans = parameters.stream()
                .map(Value::asBoolean)
                .toList();

        return new BooleanValue(compute(booleans));
    }


    protected abstract Boolean compute(List<Boolean> booleans);

}
