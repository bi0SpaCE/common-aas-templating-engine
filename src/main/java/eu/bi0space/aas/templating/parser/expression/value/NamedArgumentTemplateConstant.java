package eu.bi0space.aas.templating.parser.expression.value;

/**
 * NamedArgumentList constant.
 *
 * @param string
 * @param constant
 */
public record NamedArgumentTemplateConstant(String string, TemplateConstant constant) implements TemplateConstant {
    @Override
    public boolean isNamedArgument() {
        return true;
    }


    @Override
    public NamedArgumentTemplateConstant asNamedArgumentConstant() {
        return this;
    }
}
