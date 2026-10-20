package eu.bi0space.aas.templating.context.scope;

import org.eclipse.digitaltwin.aas4j.v3.model.Reference;

import java.time.Instant;


public class DppContext extends TemplateContext {
    private final Reference dpp;


    public DppContext(Reference process, Reference batch, Instant batchStart, Instant batchEnd, double amountProduced, String unit, Reference dpp) {
        super(process, batch, batchStart, batchEnd, amountProduced, unit);
        this.dpp = dpp;
    }


    @Override
    public Reference getSelf() {
        return getDpp();
    }


    public Reference getDpp() {
        return dpp;
    }

}
