package eu.bi0space.aas.templating.parser.expression.value.aas;

import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import eu.bi0space.aas.templating.parser.expression.value.Value;


public record NamedArgumentValue(String string, Value constant) implements Value {
    @Override
    public boolean isNamedArgument() {
        return true;
    }


    @Override
    public NamedArgumentValue asNamedArgumentValue() {
        return this;
    }


    @Override
    public void accept(TemplateExpressionVisitor v) {
        v.visit(this);
    }
}
