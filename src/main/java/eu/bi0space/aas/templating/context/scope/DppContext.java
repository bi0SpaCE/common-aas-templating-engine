package eu.bi0space.aas.templating.context.scope;

import org.eclipse.digitaltwin.aas4j.v3.model.Submodel;


public class DppContext extends TemplateContext {
    private final Submodel dpp;


    public DppContext(Submodel process, Submodel batch, Submodel dpp) {
        super(process, batch);
        this.dpp = dpp;
    }


    public static Builder builder() {
        return new Builder();
    }


    @Override
    public Submodel getSelf() {
        return getDpp();
    }


    public Submodel getDpp() {
        return dpp;
    }


    public static class Builder extends TemplateContext.Builder<Builder> {
        private Submodel dpp;


        public Builder dpp(Submodel dpp) {
            this.dpp = dpp;
            return this;
        }


        @Override
        public DppContext build() {
            return new DppContext(process, batch, dpp);
        }
    }
}
