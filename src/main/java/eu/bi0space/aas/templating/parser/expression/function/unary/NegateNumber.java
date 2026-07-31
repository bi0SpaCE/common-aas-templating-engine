package eu.bi0space.aas.templating.parser.expression.function.unary;

import eu.bi0space.aas.templating.parser.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.NumberTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;

import java.util.List;


public class NegateNumber extends UnaryFunction {

    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        return super.validate(parameters) && parameters.get(0).isNumber();
    }


    @Override
    protected NumberTemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        Number n = parameters.get(0).asNumber();
        if (n.longValue() == n.doubleValue()) {
            return new NumberTemplateConstant(-n.longValue());
        }
        return new NumberTemplateConstant(-n.doubleValue());
    }
}
