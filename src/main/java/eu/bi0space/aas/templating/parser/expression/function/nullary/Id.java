package eu.bi0space.aas.templating.parser.expression.function.nullary;

import eu.bi0space.aas.templating.parser.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.StringTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;

import java.util.List;
import java.util.UUID;


public class Id extends NullaryFunction {
    @Override
    protected StringTemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        return new StringTemplateConstant(UUID.randomUUID().toString());
    }
}
