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


    public static Builder builder() {
        return new Builder();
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


    public static class Builder<S extends Builder<S>> {
        protected Reference process;
        protected Reference batch;
        protected Instant batchStart;
        protected Instant batchEnd;
        protected double amountProduced;
        protected String unit;


        @SuppressWarnings("unchecked")
        protected S self() {
            return (S) this;
        }


        public S process(Reference process) {
            this.process = process;
            return self();
        }


        public S batch(Reference batch) {
            this.batch = batch;
            return self();
        }


        public S batchStart(Instant batchStart) {
            this.batchStart = batchStart;
            return self();
        }


        public S batchEnd(Instant batchEnd) {
            this.batchEnd = batchEnd;
            return self();
        }


        public S amountProduced(double amountProduced) {
            this.amountProduced = amountProduced;
            return self();
        }


        public S unit(String unit) {
            this.unit = unit;
            return self();
        }


        public TemplateContext build() {
            return new TemplateContext(process, batch, batchStart, batchEnd, amountProduced, unit);
        }
    }
}
