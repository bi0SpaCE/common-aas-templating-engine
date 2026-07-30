package eu.bi0space.aas.templating.parser.expression.function;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.TemplateExpression;
import eu.bi0space.aas.templating.parser.expression.value.NamedArgumentTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.StringTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;

import java.util.List;


/**
 * Not happy with the package this is in....
 */
public class NamedArgumentFunction extends Function {

    @Override
    public TemplateConstant evaluate(EvaluationContext context) {
        List<TemplateExpression> parameters = getParameters();
        if (validate(parameters)) {
            return new NamedArgumentTemplateConstant(((StringTemplateConstant) parameters.get(0)).value(), parameters.get(1).evaluate(context));
        }
        throw new IllegalArgumentException("NamedArgument malformed");
    }


    private boolean validate(List<TemplateExpression> parameters) {
        return parameters.size() == 2 && parameters.get(0) instanceof StringTemplateConstant;
    }
}
