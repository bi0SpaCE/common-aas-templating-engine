package eu.bi0space.aas.templating.parser.expression.value;

import java.time.LocalDateTime;
import java.time.ZoneOffset;


public record DateTimeValue(LocalDateTime value) implements Value {
    @Override
    public boolean isDateTime() {
        return true;
    }


    @Override
    public LocalDateTime asLocalDateTime() {
        return value;
    }


    @Override
    public double distanceTo(Value other) {
        if (!other.isDateTime()) {
            throw new IllegalArgumentException(String.format("Cannot compare number with %s", other.getClass().getSimpleName()));
        }
        return Math.abs(value.toInstant(ZoneOffset.UTC).toEpochMilli() - other.asLocalDateTime().toInstant(ZoneOffset.UTC).toEpochMilli());
    }

    @Override
    public int compareTo(Value other) {
        if (!other.isDateTime()) {
            throw new IllegalArgumentException(String.format("Cannot compare date time with %s", other.getClass().getSimpleName()));
        }
        return value.compareTo(other.asLocalDateTime());
    }


    public static DateTimeValue parseLocalDateTime(String localDateTimeString) {
        if (localDateTimeString.endsWith("Z")) {
            return new DateTimeValue(LocalDateTime.parse(localDateTimeString.substring(0, localDateTimeString.length() - 1)));
        }
        return new DateTimeValue(LocalDateTime.parse(localDateTimeString));
    }
}
