package eu.bi0space.aas.templating.parser.expression.function.datetime;

import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.NumberValue;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Function;


public abstract class DateTimeFunction extends UnconditionalFunction {
    @Override
    protected void validate(List<Value> parameters) {
        if (parameters.size() != 1 || !parameters.get(0).isString()) {
            doThrow(parameters);
        }
    }


    @Override
    protected Value eval(EvaluationContext context, List<Value> parameters) {
        return new NumberValue(accessor().apply(LocalDateTime.parse(parameters.get(0).asString())));
    }


    protected abstract Function<LocalDateTime, Integer> accessor();
}
