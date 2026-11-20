package eu.bi0space.aas.templating.model.expression.value;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;


public record NumberValue(Number value) implements Value {

    public static NumberValue parseDouble(String doubleString) {
        return new NumberValue(Double.parseDouble(doubleString));
    }


    public static NumberValue parseLong(String longString) {
        return new NumberValue(Long.parseLong(longString));
    }



    public static NumberValue parseInt(String longString) {
        return new NumberValue(Integer.parseInt(longString));
    }


    @Override
    public double distanceTo(Value other) {
        if (!other.isNumber()) {
            throw new MalformedTemplateExpressionException(String.format("Cannot compare number with %s", other.getClass().getSimpleName()));
        }
        return Math.abs(value.doubleValue() - other.asNumber().doubleValue());
    }


    @Override
    public int compareTo(Value other) {
        if (!other.isNumber()) {
            throw new MalformedTemplateExpressionException(String.format("Cannot compare number with %s", other.getClass().getSimpleName()));
        }
        return Double.compare(value.doubleValue(), other.asNumber().doubleValue());
    }


    @Override
    public boolean isNumber() {
        return true;
    }


    @Override
    public Number asNumber() {
        return value;
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
