package eu.bi0space.aas.templating.parser.expression.function.unary;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.NumberTemplateConstant;

import java.util.List;


public class NegateNumber extends UnaryFunction {

    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        return super.validate(parameters) && parameters.get(0).isNumber();
    }


    @Override
    protected NumberTemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        return new NumberTemplateConstant(-parameters.get(0).asNumberConstant().value().doubleValue());
    }
}
