package eu.bi0space.aas.templating.parser.expression.function.nullary;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import eu.bi0space.aas.templating.parser.expression.value.StringValue;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.List;
import java.util.UUID;


public class Id extends NullaryFunction {
    @Override
    public StringValue eval(EvaluationContext context, List<Value> parameters) {
        return new StringValue(UUID.randomUUID().toString());
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
