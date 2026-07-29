package eu.bi0space.aas.templating.parser.expression.function.datetime;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.Constant;
import eu.bi0space.aas.templating.parser.expression.value.NumberConstant;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Function;


public abstract class DateTimeFunction extends UnconditionalFunction {
    @Override
    protected boolean validate(List<Constant> parameters) {
        return parameters.size() == 1 && parameters.get(0).isDateTime();
    }


    @Override
    protected Constant eval(EvaluationContext context, List<Constant> parameters) {
        return new NumberConstant(accessor().apply(parameters.getFirst().asDateTimeConstant().dateTime()));
    }


    protected abstract Function<LocalDateTime, Integer> accessor();

}
