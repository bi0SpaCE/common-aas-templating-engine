package eu.bi0space.aas.templating.parser.expression.function.unary;

import eu.bi0space.aas.templating.parser.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.BooleanValue;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.List;


public class NegateBoolean extends UnaryFunction {

    @Override
    protected boolean validate(List<Value> parameters) {
        return super.validate(parameters) && parameters.get(0).isBoolean();
    }


    @Override
    protected Value eval(EvaluationContext context, List<Value> parameters) {
        return new BooleanValue(!parameters.get(0).asBoolean());
    }
}
