package eu.bi0space.aas.templating.parser.expression.function.unary;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.BooleanTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;

import java.util.List;


public class NegateBoolean extends UnaryFunction {

    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        return super.validate(parameters) && parameters.get(0).isBoolean();
    }


    @Override
    protected TemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        return new BooleanTemplateConstant(!parameters.get(0).asBooleanConstant().value());
    }
}
