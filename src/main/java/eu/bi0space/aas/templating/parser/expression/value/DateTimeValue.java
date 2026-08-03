package eu.bi0space.aas.templating.parser.expression.value;

import java.time.LocalDateTime;


public record DateTimeValue(LocalDateTime value) implements Value {
    @Override
    public boolean isDateTime() {
        return true;
    }


    @Override
    public LocalDateTime asLocalDateTime() {
        return value;
    }

}
