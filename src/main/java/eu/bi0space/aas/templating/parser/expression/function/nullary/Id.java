package eu.bi0space.aas.templating.parser.expression.function.nullary;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.StringTemplateConstant;

import java.util.List;
import java.util.UUID;


public class Id extends NullaryFunction {
    @Override
    protected StringTemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        return new StringTemplateConstant(UUID.randomUUID().toString());
    }
}
