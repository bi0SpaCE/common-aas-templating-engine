package eu.bi0space.aas.templating.parser.expression.function.logical;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.BooleanTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;

import java.util.List;


public abstract class LogicalFunction extends UnconditionalFunction {
    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        return parameters.stream().allMatch(TemplateConstant::isBoolean);
    }


    @Override
    protected TemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        List<Boolean> booleans = parameters.stream()
                .map(TemplateConstant::asBooleanConstant)
                .map(BooleanTemplateConstant::value)
                .toList();

        return new BooleanTemplateConstant(compute(booleans));
    }


    protected abstract Boolean compute(List<Boolean> booleans);

}
