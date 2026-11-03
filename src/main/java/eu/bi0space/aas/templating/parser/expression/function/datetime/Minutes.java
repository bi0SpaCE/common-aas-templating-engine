package eu.bi0space.aas.templating.parser.expression.function.datetime;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;

import java.time.LocalDateTime;
import java.util.function.Function;


public class Minutes extends DateTimeFunction {

    protected Function<LocalDateTime, Integer> accessor() {
        return LocalDateTime::getMinute;
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
