package eu.bi0space.aas.templating.parser.expression.value;

public record BooleanTemplateConstant(Boolean value) implements TemplateConstant {

    public static BooleanTemplateConstant parse(String string) {
        return new BooleanTemplateConstant(Boolean.parseBoolean(string));
    }


    public static BooleanTemplateConstant FALSE() {return new BooleanTemplateConstant(false);}
    public static BooleanTemplateConstant TRUE() {return new BooleanTemplateConstant(true);}


    @Override
    public boolean isBoolean() {
        return true;
    }


    @Override
    public Boolean asBoolean() {
        return value;
    }

}
