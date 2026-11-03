package eu.bi0space.aas.templating.parser.expression.function.datetime;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;

import java.time.LocalDateTime;
import java.util.function.Function;


public class Month extends DateTimeFunction {

    protected Function<LocalDateTime, Integer> accessor() {
        // TODO i think month as number is better, e.g. for further calculations, similarity to year, day, hour, ... . Should be specified
        return LocalDateTime::getMonthValue;
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
