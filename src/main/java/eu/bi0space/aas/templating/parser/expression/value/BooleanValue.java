package eu.bi0space.aas.templating.parser.expression.value;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;


public record BooleanValue(Boolean value) implements Value {

    public static BooleanValue parse(String string) {
        return new BooleanValue(Boolean.parseBoolean(string));
    }


    public static BooleanValue FALSE() {return new BooleanValue(false);}


    public static BooleanValue TRUE() {return new BooleanValue(true);}


    @Override
    public boolean isBoolean() {
        return true;
    }


    @Override
    public Boolean asBoolean() {
        return value;
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
