package eu.bi0space.aas.templating.parser.expression.value;

public record StringTemplateConstant(String value) implements TemplateConstant {
    @Override
    public boolean isString() {
        return true;
    }


    @Override
    public StringTemplateConstant asStringConstant() {
        return this;
    }
}
