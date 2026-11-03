package eu.bi0space.aas.templating.parser.expression.function;

import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import eu.bi0space.aas.templating.parser.expression.TemplateExpression;
import eu.bi0space.aas.templating.parser.expression.value.StringValue;
import eu.bi0space.aas.templating.parser.expression.value.Value;
import eu.bi0space.aas.templating.parser.expression.value.aas.NamedArgumentValue;

import java.util.List;


/**
 * Not happy with the package this is in....
 */
public class NamedArgumentFunction extends Function {

    @Override
    public Value evaluate(EvaluationContext context) throws EnvironmentCommunicationException {
        List<TemplateExpression> parameters = getParameters();
        if (validate(parameters)) {
            return new NamedArgumentValue(((StringValue) parameters.get(0)).value(), parameters.get(1).evaluate(context));
        }
        throw new MalformedTemplateExpressionException("NamedArgument malformed");
    }


    @Override
    public void accept(TemplateExpressionVisitor v) {
        v.visit(this);
    }


    private boolean validate(List<TemplateExpression> parameters) {
        return parameters.size() == 2 && parameters.get(0) instanceof StringValue;
    }
}
