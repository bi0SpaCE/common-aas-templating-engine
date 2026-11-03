package eu.bi0space.aas.templating.parser.expression.value.aas;

import eu.bi0space.aas.templating.parser.Visitor;
import eu.bi0space.aas.templating.parser.expression.value.Value;


public enum AasContext implements Value {
    PROCESS,
    THIS,
    BATCH,
    DPP,
    VAR;


    @Override
    public boolean isAasContext() {
        return true;
    }


    @Override
    public AasContext asAasContext() {
        return this;
    }


    @Override
    public void accept(Visitor v) {
        v.visit(this);
    }
}
