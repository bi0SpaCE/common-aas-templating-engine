package eu.bi0space.aas.templating.parser.expression.value;

public record BooleanTemplateConstant(Boolean value) implements TemplateConstant {

    @Override
    public boolean isBoolean() {
        return true;
    }


    @Override
    public BooleanTemplateConstant asBooleanConstant() {
        return this;
    }


    public static BooleanTemplateConstant parse(String string) {
        return new BooleanTemplateConstant(Boolean.parseBoolean(string));
    }

}
