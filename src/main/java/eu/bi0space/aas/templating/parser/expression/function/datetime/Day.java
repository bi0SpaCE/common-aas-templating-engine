package eu.bi0space.aas.templating.parser.expression.function.datetime;

import java.time.LocalDateTime;
import java.util.function.Function;


public class Day extends DateTimeFunction {

    protected Function<LocalDateTime, Integer> accessor() {
        // TODO this is intuitive imo, but should be specified
        return LocalDateTime::getDayOfMonth;
    }
}
