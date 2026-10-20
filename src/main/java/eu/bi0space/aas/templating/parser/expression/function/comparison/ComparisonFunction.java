package eu.bi0space.aas.templating.parser.expression.function.comparison;

import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.BooleanValue;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.List;


public abstract class ComparisonFunction extends UnconditionalFunction {

    @Override
    protected void validate(List<Value> parameters) {
        if (parameters.stream().map(Object::getClass).distinct().count() != 1 || parameters.size() != 2) {
            doThrow(parameters);
        }
    }


    @Override
    protected BooleanValue eval(EvaluationContext context, List<Value> parameters) {
        Value left = parameters.get(0);
        Value right = parameters.get(1);
        return new BooleanValue(compare(left, right));
    }


    protected abstract boolean compare(Value left, Value right);
}
