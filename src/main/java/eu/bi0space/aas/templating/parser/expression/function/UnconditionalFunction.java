package eu.bi0space.aas.templating.parser.expression.function;

import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.List;


/**
 * Unconditional meaning all parameters can be evaluated before the actual function is called, because they are needed either way.
 */
public abstract class UnconditionalFunction extends Function {

    protected void doThrow(List<Value> parameters) throws MalformedTemplateExpressionException {
        throw new MalformedTemplateExpressionException(String.format("%s does not support parameters %s", this.getClass().getSimpleName(), parameters));
    }


    public abstract void validate(List<Value> parameters) throws MalformedTemplateExpressionException;


    public abstract Value eval(EvaluationContext context, List<Value> parameters) throws EnvironmentCommunicationException;

}
