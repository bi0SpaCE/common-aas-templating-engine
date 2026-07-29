package eu.bi0space.aas.templating.parser.expression.function.aggregate;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;

import java.util.List;


public class Interval extends AggregateFunction {

    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        if (!super.validate(parameters)) {
            return false;
        }
        TemplateConstant first = parameters.get(0);
        // TODO what does interval do again
        return first.isNumber();
    }


    @Override
    protected TemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        // TODO what does interval do again

        return null;
    }

}
