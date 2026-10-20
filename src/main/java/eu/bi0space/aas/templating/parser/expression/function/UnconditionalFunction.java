package eu.bi0space.aas.templating.parser.expression.function;

import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.parser.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.parser.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.parser.expression.TemplateExpression;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.ArrayList;
import java.util.List;


/**
 * Unconditional meaning all parameters can be evaluated before the actual function is called, because they are needed either way.
 */
public abstract class UnconditionalFunction extends Function {

    public final Value evaluate(EvaluationContext context) throws EnvironmentCommunicationException {
        List<Value> evaluatedParameters = new ArrayList<>();
        for (TemplateExpression param: getParameters()) {
            Value evaluate = param.evaluate(context);
            evaluatedParameters.add(evaluate);
        }

        validate(evaluatedParameters);

        return eval(context, evaluatedParameters);
    }


    protected void doThrow(List<Value> parameters) throws MalformedTemplateExpressionException {
        throw new MalformedTemplateExpressionException(String.format("%s does not support parameters %s", this.getClass().getSimpleName(), parameters));
    }


    protected abstract void validate(List<Value> parameters) throws MalformedTemplateExpressionException;


    protected abstract Value eval(EvaluationContext context, List<Value> parameters) throws EnvironmentCommunicationException;

}
