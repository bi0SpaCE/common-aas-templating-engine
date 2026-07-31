package eu.bi0space.aas.templating.parser.expression.function;

import eu.bi0space.aas.templating.parser.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;

import java.util.List;


/**
 * Unconditional meaning all parameters can be evaluated before the actual function is called, because they are needed either way.
 */
public abstract class UnconditionalFunction extends Function {

    public final TemplateConstant evaluate(EvaluationContext context) {
        List<TemplateConstant> evaluatedParameters = getParameters().stream()
                .map(param -> param.evaluate(context))
                .toList();

        if (validate(evaluatedParameters)) {
            return eval(context, evaluatedParameters);
        }
        throw new IllegalArgumentException(String.format("Function '%s' does not support parameters %s", this.getClass().getSimpleName(), evaluatedParameters));
    }


    protected abstract boolean validate(List<TemplateConstant> parameters);


    protected abstract TemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters);

}
