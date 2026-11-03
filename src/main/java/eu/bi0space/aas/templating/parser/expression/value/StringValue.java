package eu.bi0space.aas.templating.parser.expression.value;

import eu.bi0space.aas.templating.parser.Visitor;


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
    public void accept(Visitor v) {
        v.visit(this);
    }
}
