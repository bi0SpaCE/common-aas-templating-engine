package eu.bi0space.aas.templating.context.scope;

import org.eclipse.digitaltwin.aas4j.v3.model.KeyTypes;
import org.eclipse.digitaltwin.aas4j.v3.model.Reference;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultKey;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultReference;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;


public class ContextBuilderTest {

    private static Reference asSubmodelReference(String id) {
        return new DefaultReference.Builder()
                .keys(List.of(new DefaultKey.Builder().type(KeyTypes.SUBMODEL).value(id).build()))
                .build();
    }


    @Test
    public void testTemplateContextBuilder() {
        Reference process = asSubmodelReference("bi0space-process");
        Reference batch = asSubmodelReference("bi0space-batch");
        Instant start = Instant.parse("2026-01-01T00:00:00Z");
        Instant end = Instant.parse("2026-01-02T00:00:00Z");

        TemplateContext context = TemplateContext.builder()
                .process(process)
                .batch(batch)
                .batchStart(start)
                .batchEnd(end)
                .amountProduced(42.0)
                .unit("liters")
                .build();

        assertSame(process, context.getProcess());
        assertSame(batch, context.getBatch());
        assertEquals(start, context.getBatchStart());
        assertEquals(end, context.getBatchEnd());
        assertEquals(42.0, context.getAmountProduced());
        assertEquals("liters", context.getUnit());
        assertSame(batch, context.getSelf());
    }


    @Test
    public void testDppContextBuilder() {
        Reference process = asSubmodelReference("bi0space-process");
        Reference batch = asSubmodelReference("bi0space-batch");
        Reference dpp = asSubmodelReference("bi0space-dpp");
        Instant start = Instant.parse("2026-01-01T00:00:00Z");
        Instant end = Instant.parse("2026-01-02T00:00:00Z");

        DppContext context = DppContext.builder()
                .process(process)
                .batch(batch)
                .batchStart(start)
                .batchEnd(end)
                .amountProduced(42.0)
                .unit("liters")
                .dpp(dpp)
                .build();

        assertSame(process, context.getProcess());
        assertSame(batch, context.getBatch());
        assertEquals(start, context.getBatchStart());
        assertEquals(end, context.getBatchEnd());
        assertEquals(42.0, context.getAmountProduced());
        assertEquals("liters", context.getUnit());
        assertSame(dpp, context.getDpp());
        assertSame(dpp, context.getSelf());
    }
}
