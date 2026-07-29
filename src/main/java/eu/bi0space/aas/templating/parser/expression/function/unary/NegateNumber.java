package eu.bi0space.aas.templating.parser.expression.function.unary;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.Constant;
import eu.bi0space.aas.templating.parser.expression.value.NumberConstant;

import java.util.List;


public class NegateNumber extends UnaryFunction {

    @Override
    protected boolean validate(List<Constant> parameters) {
        return super.validate(parameters) && parameters.get(0).isNumber();
    }


    @Override
    protected NumberConstant eval(EvaluationContext context, List<Constant> parameters) {
        return new NumberConstant(-parameters.get(0).asNumberConstant().value().doubleValue());
    }
}
