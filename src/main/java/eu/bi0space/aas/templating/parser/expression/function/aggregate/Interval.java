package eu.bi0space.aas.templating.parser.expression.function.aggregate;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.Constant;

import java.util.List;


public class Interval extends AggregateFunction {

    @Override
    protected boolean validate(List<Constant> parameters) {
        if (!super.validate(parameters)) {
            return false;
        }
        Constant first = parameters.getFirst();
        // TODO what does interval do again
        return first.isNumber();
    }


    @Override
    protected Constant eval(EvaluationContext context, List<Constant> parameters) {
        // TODO what does interval do again

        return null;
    }

}
