package eu.bi0space.aas.templating.parser.expression.function.aggregate;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.Constant;
import eu.bi0space.aas.templating.parser.expression.value.NumberConstant;

import java.util.List;


public class Avg extends AggregateFunction {

    @Override
    protected boolean validate(List<Constant> parameters) {
        if (!super.validate(parameters)) {
            return false;
        }
        Constant first = parameters.getFirst();
        return first.isNumber();
    }


    @Override
    protected Constant eval(EvaluationContext context, List<Constant> parameters) {
        return avgNumber(parameters.stream().map(Constant::asNumberConstant).toList());
    }


    private NumberConstant avgNumber(List<NumberConstant> numbers) {
        return numbers.stream()
                .map(NumberConstant::value)
                .map(Number::doubleValue)
                .reduce(Double::sum)
                .map(d -> d / numbers.size())
                .map(NumberConstant::new)
                .orElseThrow();
    }
}
