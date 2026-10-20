package eu.bi0space.aas.templating.context.scope;

import org.eclipse.digitaltwin.aas4j.v3.model.Reference;

import java.time.Instant;


public class TemplateContext {
    private final Reference process;
    private final Reference batch;
    private final Instant batchStart;
    private final Instant batchEnd;
    private final double amountProduced;
    private final String unit;


    public TemplateContext(Reference process, Reference batch, Instant batchStart, Instant batchEnd, double amountProduced, String unit) {
        this.process = process;
        this.batch = batch;
        this.batchStart = batchStart;
        this.batchEnd = batchEnd;
        this.amountProduced = amountProduced;
        this.unit = unit;
    }


    public Reference getSelf() {
        return getBatch();
    }


    public Reference getProcess() {
        return process;
    }


    public Reference getBatch() {
        return batch;
    }


    public Instant getBatchStart() {
        return batchStart;
    }


    public Instant getBatchEnd() {
        return batchEnd;
    }


    public double getAmountProduced() {
        return amountProduced;
    }


    public String getUnit() {
        return unit;
    }
}
