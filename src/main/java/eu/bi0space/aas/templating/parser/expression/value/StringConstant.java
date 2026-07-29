package eu.bi0space.aas.templating.parser.expression.value;

public record StringConstant(String value) implements Constant {
    @Override
    public boolean isString() {
        return true;
    }


    @Override
    public StringConstant asStringConstant() {
        return this;
    }
}
