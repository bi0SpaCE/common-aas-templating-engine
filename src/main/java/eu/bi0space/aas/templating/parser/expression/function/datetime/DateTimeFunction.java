package eu.bi0space.aas.templating.parser.expression.function.datetime;

import eu.bi0space.aas.templating.parser.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.NumberTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Function;


public abstract class DateTimeFunction extends UnconditionalFunction {
    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        return parameters.size() == 1 && parameters.get(0).isString();
    }


    @Override
    protected TemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        return new NumberTemplateConstant(accessor().apply(LocalDateTime.parse(parameters.get(0).asString())));
    }


    protected abstract Function<LocalDateTime, Integer> accessor();

}
