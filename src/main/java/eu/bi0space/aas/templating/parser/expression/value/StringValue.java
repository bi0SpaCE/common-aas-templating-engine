package eu.bi0space.aas.templating.parser.expression.value;

import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;


public record StringValue(String value) implements Value {
    @Override
    public boolean isString() {
        return true;
    }


    @Override
    public String asString() {
        return value;
    }


    @Override
    public void accept(TemplateExpressionVisitor v) {
        v.visit(this);
    }
}
