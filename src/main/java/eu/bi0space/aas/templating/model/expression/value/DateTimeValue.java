package eu.bi0space.aas.templating.model.expression.value;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;

import java.time.Instant;


public record DateTimeValue(Instant value) implements Value {
    public static DateTimeValue parseLocalDateTime(String localDateTimeString) {
        return new DateTimeValue(Instant.parse(localDateTimeString));
    }


    @Override
    public boolean isInstant() {
        return true;
    }


    @Override
    public Instant asInstant() {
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
        if (!other.isInstant()) {
            throw new MalformedTemplateExpressionException(String.format("Cannot compare number with %s", other.getClass().getSimpleName()));
        }
        return Math.abs(asInstant().toEpochMilli() - other.asInstant().toEpochMilli());
    }


    @Override
    public int compareTo(Value other) {
        if (!other.isInstant()) {
            throw new MalformedTemplateExpressionException(String.format("Cannot compare date time with %s", other.getClass().getSimpleName()));
        }
        return asInstant().compareTo(other.asInstant());
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
