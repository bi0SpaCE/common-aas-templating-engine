package eu.bi0space.aas.templating.context.scope;

import org.eclipse.digitaltwin.aas4j.v3.model.Submodel;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultSubmodel;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;


public class ContextBuilderTest {

    private Submodel asSubmodel(String id) {
        return new DefaultSubmodel.Builder()
                .id(id)
                .build();
    }

    @Test
    public void testTemplateContextBuilder() {
        Submodel process = asSubmodel("bi0space-process");
        Submodel batch = asSubmodel("bi0space-batch");

        TemplateContext context = TemplateContext.builder()
                .process(process)
                .batch(batch)
                .build();

        assertSame(process, context.getProcess());
        assertSame(batch, context.getBatch());
        assertSame(batch, context.getSelf());
    }


    @Test
    public void testDppContextBuilder() {
        Submodel process = asSubmodel("bi0space-process");
        Submodel batch = asSubmodel("bi0space-batch");
        Submodel dpp = asSubmodel("bi0space-dpp");

        DppContext context = DppContext.builder()
                .process(process)
                .batch(batch)
                .dpp(dpp)
                .build();

        assertSame(process, context.getProcess());
        assertSame(batch, context.getBatch());
        assertSame(dpp, context.getDpp());
        assertSame(dpp, context.getSelf());
    }
}
