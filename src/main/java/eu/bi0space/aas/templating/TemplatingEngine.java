package eu.bi0space.aas.templating;

import eu.bi0space.aas.templating.parser.TemplateExpressionParser;
import eu.bi0space.aas.templating.context.EvaluationContextImpl;
import eu.bi0space.aas.templating.parser.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.parser.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.parser.expression.value.Value;


/**
 * The templating engine(tm).
 */
public class TemplatingEngine {

    private final EvaluationContextImpl evaluationContext;


    public TemplatingEngine(EvaluationContextImpl evaluationContext) {
        this.evaluationContext = evaluationContext;
    }


    public Value evaluate(String templateExpression) throws MalformedTemplateExpressionException, EnvironmentCommunicationException {
        return new TemplateExpressionParser(templateExpression)
                .parseExpression()
                .evaluate(evaluationContext);
    }

}
