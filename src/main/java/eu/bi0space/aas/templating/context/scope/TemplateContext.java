package eu.bi0space.aas.templating.context.scope;

import org.eclipse.digitaltwin.aas4j.v3.model.Submodel;


public class TemplateContext {
    private final Submodel process;
    private final Submodel batch;

    public TemplateContext(Submodel process, Submodel batch) {
        this.process = process;
        this.batch = batch;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Submodel getSelf() {
        return getBatch();
    }

    public Submodel getProcess() {
        return process;
    }

    public Submodel getBatch() {
        return batch;
    }

    public static class Builder<S extends Builder<S>> {
        protected Submodel process;
        protected Submodel batch;

        @SuppressWarnings("unchecked")
        protected S self() {
            return (S) this;
        }

        public S process(Submodel process) {
            this.process = process;
            return self();
        }

        public S batch(Submodel batch) {
            this.batch = batch;
            return self();
        }

        public TemplateContext build() {
            return new TemplateContext(process, batch);
        }
    }
}
