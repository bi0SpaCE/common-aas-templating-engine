package eu.bi0space.aas.templating.parser.expression.function.nullary;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.DateTimeTemplateConstant;

import java.time.LocalDateTime;
import java.util.List;


public class Now extends NullaryFunction {
    @Override
    protected DateTimeTemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        return new DateTimeTemplateConstant(LocalDateTime.now());
    }
}
