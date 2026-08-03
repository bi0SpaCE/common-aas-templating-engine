package eu.bi0space.aas.templating.parser.expression.function;

import eu.bi0space.aas.templating.parser.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.List;


/**
 * Unconditional meaning all parameters can be evaluated before the actual function is called, because they are needed either way.
 */
public abstract class UnconditionalFunction extends Function {

    public final Value evaluate(EvaluationContext context) {
        List<Value> evaluatedParameters = getParameters().stream()
                .map(param -> param.evaluate(context))
                .toList();

        if (validate(evaluatedParameters)) {
            return eval(context, evaluatedParameters);
        }
        throw new IllegalArgumentException(String.format("Function '%s' does not support parameters %s", this.getClass().getSimpleName(), evaluatedParameters));
    }


    protected abstract boolean validate(List<Value> parameters);


    protected abstract Value eval(EvaluationContext context, List<Value> parameters);

}
