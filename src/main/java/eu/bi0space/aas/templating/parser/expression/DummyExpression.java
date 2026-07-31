package eu.bi0space.aas.templating.parser.expression;

import eu.bi0space.aas.templating.parser.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;

import java.util.ArrayList;
import java.util.List;


/**
 * Dummy expression to collect parameters
 */
public class DummyExpression implements TemplateExpression {

    private final List<TemplateExpression> parameters = new ArrayList<>();


    @Override
    public TemplateConstant evaluate(EvaluationContext context) {
        throw new UnsupportedOperationException("DummyExpression was evaluated");
    }


    @Override
    public void addParameter(TemplateExpression parameter) {
        parameters.add(parameter);
    }


    public List<TemplateExpression> parameters() {
        return parameters;
    }
}
