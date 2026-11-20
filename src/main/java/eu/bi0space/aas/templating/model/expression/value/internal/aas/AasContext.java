package eu.bi0space.aas.templating.model.expression.value.internal.aas;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.model.expression.value.Value;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;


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
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
