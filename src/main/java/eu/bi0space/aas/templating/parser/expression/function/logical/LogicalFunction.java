package eu.bi0space.aas.templating.parser.expression.function.logical;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.BooleanConstant;
import eu.bi0space.aas.templating.parser.expression.value.Constant;

import java.util.List;


public abstract class LogicalFunction extends UnconditionalFunction {
    @Override
    protected boolean validate(List<Constant> parameters) {
        return parameters.stream().allMatch(Constant::isBoolean);
    }


    @Override
    protected Constant eval(EvaluationContext context, List<Constant> parameters) {
        List<Boolean> booleans = parameters.stream()
                .map(Constant::asBooleanConstant)
                .map(BooleanConstant::value)
                .toList();

        return new BooleanConstant(compute(booleans));
    }


    protected abstract Boolean compute(List<Boolean> booleans);

}
