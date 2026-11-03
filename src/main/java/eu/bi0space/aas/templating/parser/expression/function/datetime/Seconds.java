package eu.bi0space.aas.templating.parser.expression.function.datetime;

import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;

import java.time.LocalDateTime;
import java.util.function.Function;


public class Seconds extends DateTimeFunction {

    protected Function<LocalDateTime, Integer> accessor() {
        return LocalDateTime::getSecond;
    }


    @Override
    public void accept(TemplateExpressionVisitor v) {
        v.visit(this);
    }
}
