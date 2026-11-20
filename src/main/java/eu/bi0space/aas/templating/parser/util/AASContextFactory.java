package eu.bi0space.aas.templating.parser.util;

import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.parser.Node;
import eu.bi0space.aas.templating.parser.ast.KW_BATCH;
import eu.bi0space.aas.templating.parser.ast.KW_DPP;
import eu.bi0space.aas.templating.parser.ast.KW_PROCESS;
import eu.bi0space.aas.templating.parser.ast.KW_THIS;
import eu.bi0space.aas.templating.parser.ast.KW_VAR;
import eu.bi0space.aas.templating.model.expression.value.internal.aas.AasContext;

import java.util.Map;


public class AASContextFactory {

    private static final Map<Class<? extends Node>, AasContext> FACTORIES =
            Map.ofEntries(
                    Map.entry(KW_PROCESS.class, AasContext.PROCESS),
                    Map.entry(KW_VAR.class, AasContext.VAR),
                    Map.entry(KW_DPP.class, AasContext.DPP),
                    Map.entry(KW_BATCH.class, AasContext.BATCH),
                    Map.entry(KW_THIS.class, AasContext.THIS));


    private AASContextFactory() {
    }


    public static AasContext getFor(Node operator) {
        AasContext context = FACTORIES.get(operator.getClass());
        if (context == null) {
            throw new MalformedTemplateExpressionException(
                    "AAS context %s not supported".formatted(operator));
        }
        return context;
    }
}
