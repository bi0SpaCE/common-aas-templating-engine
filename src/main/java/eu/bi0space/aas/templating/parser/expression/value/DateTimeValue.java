package eu.bi0space.aas.templating.parser.expression.value;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;

import java.time.LocalDateTime;
import java.time.ZoneOffset;


public record DateTimeValue(LocalDateTime value) implements Value {
    public static DateTimeValue parseLocalDateTime(String localDateTimeString) {
        if (localDateTimeString.endsWith("Z")) {
            return new DateTimeValue(LocalDateTime.parse(localDateTimeString.substring(0, localDateTimeString.length() - 1)));
        }
        return new DateTimeValue(LocalDateTime.parse(localDateTimeString));
    }


    @Override
    public boolean isDateTime() {
        return true;
    }


    @Override
    public LocalDateTime asLocalDateTime() {
        return value;
    }


    /**
     * Calculates the time difference in milliseconds between the two values.
     *
     * @param other the {@code Value} to calculate the distance to.
     * @return the time difference in milliseconds between the two values.
     */
    @Override
    public double distanceTo(Value other) {
        if (!other.isDateTime()) {
            throw new MalformedTemplateExpressionException(String.format("Cannot compare number with %s", other.getClass().getSimpleName()));
        }
        return Math.abs(value.toInstant(ZoneOffset.UTC).toEpochMilli() - other.asLocalDateTime().toInstant(ZoneOffset.UTC).toEpochMilli());
    }


    @Override
    public int compareTo(Value other) {
        if (!other.isDateTime()) {
            throw new MalformedTemplateExpressionException(String.format("Cannot compare date time with %s", other.getClass().getSimpleName()));
        }
        return value.compareTo(other.asLocalDateTime());
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
