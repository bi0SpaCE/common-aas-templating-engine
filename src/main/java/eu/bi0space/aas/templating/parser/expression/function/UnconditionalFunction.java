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

        validate(evaluatedParameters);

        return eval(context, evaluatedParameters);
    }


    protected void doThrow(List<Value> parameters)throws IllegalArgumentException {
        throw new IllegalArgumentException(String.format("%s does not support parameters %s", this.getClass().getSimpleName(), parameters));
    }


    protected abstract void validate(List<Value> parameters) throws IllegalArgumentException;


    protected abstract Value eval(EvaluationContext context, List<Value> parameters);

}
