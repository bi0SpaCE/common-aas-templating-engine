package eu.bi0space.aas.templating.parser.expression.function.datetime;

import eu.bi0space.aas.templating.parser.Visitor;

import java.time.LocalDateTime;
import java.util.function.Function;


public class Minutes extends DateTimeFunction {

    protected Function<LocalDateTime, Integer> accessor() {
        return LocalDateTime::getMinute;
    }


    @Override
    public void accept(Visitor v) {
        v.visit(this);
    }
}
