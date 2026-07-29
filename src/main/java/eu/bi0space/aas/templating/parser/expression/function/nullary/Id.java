package eu.bi0space.aas.templating.parser.expression.function.nullary;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.Constant;
import eu.bi0space.aas.templating.parser.expression.value.StringConstant;

import java.util.List;
import java.util.UUID;


public class Id extends NullaryFunction {
    @Override
    protected StringConstant eval(EvaluationContext context, List<Constant> parameters) {
        return new StringConstant(UUID.randomUUID().toString());
    }
}
