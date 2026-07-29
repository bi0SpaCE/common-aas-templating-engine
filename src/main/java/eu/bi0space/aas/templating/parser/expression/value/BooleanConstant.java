package eu.bi0space.aas.templating.parser.expression.value;

public record BooleanConstant(Boolean value) implements Constant {

    @Override
    public boolean isBoolean() {
        return true;
    }


    @Override
    public BooleanConstant asBooleanConstant() {
        return this;
    }
}
