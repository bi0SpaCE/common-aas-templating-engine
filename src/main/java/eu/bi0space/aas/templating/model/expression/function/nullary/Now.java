package eu.bi0space.aas.templating.model.expression.function.nullary;

import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.model.expression.value.DateTimeValue;
import eu.bi0space.aas.templating.model.expression.value.Value;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;


public class Now extends NullaryFunction {
    @Override
    public DateTimeValue eval(EvaluationContext context, List<Value> parameters) {
        return new DateTimeValue(Instant.now());
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
