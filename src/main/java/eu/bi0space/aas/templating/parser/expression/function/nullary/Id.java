package eu.bi0space.aas.templating.parser.expression.function.nullary;

import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.parser.Visitor;
import eu.bi0space.aas.templating.parser.expression.value.StringValue;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.List;
import java.util.UUID;


public class Id extends NullaryFunction {
    @Override
    protected StringValue eval(EvaluationContext context, List<Value> parameters) {
        return new StringValue(UUID.randomUUID().toString());
    }


    @Override
    public void accept(Visitor v) {
        v.visit(this);
    }
}
