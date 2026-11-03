package eu.bi0space.aas.templating;

import eu.bi0space.aas.templating.context.EvaluationContextImpl;
import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.parser.TemplateExpressionParser;
import eu.bi0space.aas.templating.parser.expression.TemplateExpression;
import eu.bi0space.aas.templating.parser.expression.value.Value;
import eu.bi0space.aas.templating.visitor.TemplateExpressionEvaluator;


/**
 * The templating engine(tm).
 */
public class TemplatingEngine {

    private final EvaluationContextImpl evaluationContext;

    public TemplatingEngine(EvaluationContextImpl evaluationContext) {
        this.evaluationContext = evaluationContext;
    }

    public Value evaluate(String templateExpression) throws MalformedTemplateExpressionException, EnvironmentCommunicationException {
        return parse(templateExpression).accept(new TemplateExpressionEvaluator(evaluationContext));
    }

    public static TemplateExpression parse(String templateExpression) throws MalformedTemplateExpressionException {
        return new TemplateExpressionParser(templateExpression).parseExpression();
    }
}
