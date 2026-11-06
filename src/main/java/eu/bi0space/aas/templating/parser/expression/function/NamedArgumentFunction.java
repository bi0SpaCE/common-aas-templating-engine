package eu.bi0space.aas.templating.parser.expression.function;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.parser.expression.TemplateExpression;
import eu.bi0space.aas.templating.parser.expression.value.StringValue;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;

import java.util.List;


/**
 * Not happy with the package this is in....
 */
public class NamedArgumentFunction extends Function {

    public boolean validate(List<TemplateExpression> parameters) {
        return parameters.size() == 2 && parameters.get(0) instanceof StringValue;
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
