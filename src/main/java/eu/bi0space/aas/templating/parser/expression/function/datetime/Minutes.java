package eu.bi0space.aas.templating.parser.expression.function.datetime;

import java.time.LocalDateTime;
import java.util.function.Function;


public class Minutes extends DateTimeFunction {

    protected Function<LocalDateTime, Integer> accessor() {
        return LocalDateTime::getMinute;
    }
}
