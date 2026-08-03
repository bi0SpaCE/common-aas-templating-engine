package eu.bi0space.aas.templating.parser.expression.value;

public record StringValue(String value) implements Value {
    @Override
    public boolean isString() {
        return true;
    }


    @Override
    public String asString() {
        return value;
    }
}
