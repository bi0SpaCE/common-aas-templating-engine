package eu.bi0space.aas.templating.parser.expression.value;

public record NumberTemplateConstant(java.lang.Number value) implements TemplateConstant {

    @Override
    public boolean isNumber() {
        return true;
    }


    @Override
    public NumberTemplateConstant asNumberConstant() {
        return this;
    }


    public static NumberTemplateConstant parseDouble(String doubleString) {
        return new NumberTemplateConstant(Double.parseDouble(doubleString));
    }
    public static NumberTemplateConstant parseInteger(String intString) {
        return new NumberTemplateConstant(Integer.parseInt(intString));
    }
}
