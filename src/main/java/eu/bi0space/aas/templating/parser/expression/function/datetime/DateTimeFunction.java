package eu.bi0space.aas.templating.parser.expression.function.datetime;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.NumberTemplateConstant;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Function;


public abstract class DateTimeFunction extends UnconditionalFunction {
    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        return parameters.size() == 1 && parameters.get(0).isDateTime();
    }


    @Override
    protected TemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        return new NumberTemplateConstant(accessor().apply(parameters.get(0).asDateTimeConstant().dateTime()));
    }


    protected abstract Function<LocalDateTime, Integer> accessor();

}
