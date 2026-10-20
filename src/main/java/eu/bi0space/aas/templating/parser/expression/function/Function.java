package eu.bi0space.aas.templating.parser.expression.function;

import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.parser.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.parser.expression.TemplateExpression;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.ArrayList;
import java.util.List;


public abstract class Function implements TemplateExpression {
    private final List<TemplateExpression> parameters = new ArrayList<>();


    @Override
    public void addParameter(TemplateExpression parameter) {
        parameters.add(parameter);
    }


    protected List<TemplateExpression> getParameters() {
        return parameters.stream().toList();
    }


    public abstract Value evaluate(EvaluationContext context) throws EnvironmentCommunicationException;
}
