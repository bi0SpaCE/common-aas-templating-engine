package eu.bi0space.aas.templating.parser.expression.function.unary;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.BooleanConstant;
import eu.bi0space.aas.templating.parser.expression.value.Constant;

import java.util.List;


public class NegateBoolean extends UnaryFunction {

    @Override
    protected boolean validate(List<Constant> parameters) {
        return super.validate(parameters) && parameters.get(0).isBoolean();
    }


    @Override
    protected Constant eval(EvaluationContext context, List<Constant> parameters) {
        return new BooleanConstant(!parameters.get(0).asBooleanConstant().value());
    }
}
