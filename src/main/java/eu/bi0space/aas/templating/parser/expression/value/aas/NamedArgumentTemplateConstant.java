package eu.bi0space.aas.templating.parser.expression.value.aas;

import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;


public record NamedArgumentTemplateConstant(String string, TemplateConstant constant) implements TemplateConstant {
    @Override
    public boolean isNamedArgument() {
        return true;
    }


    @Override
    public NamedArgumentTemplateConstant asNamedArgumentTemplateConstant() {
        return this;
    }
}
