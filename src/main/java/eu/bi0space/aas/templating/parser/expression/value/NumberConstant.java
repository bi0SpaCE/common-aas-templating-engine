package eu.bi0space.aas.templating.parser.expression.value;

public record NumberConstant(java.lang.Number value) implements Constant {

    @Override
    public boolean isNumber() {
        return true;
    }


    @Override
    public NumberConstant asNumberConstant() {
        return this;
    }
}
