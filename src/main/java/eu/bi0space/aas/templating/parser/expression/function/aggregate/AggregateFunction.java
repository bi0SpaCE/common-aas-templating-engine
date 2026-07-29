package eu.bi0space.aas.templating.parser.expression.function.aggregate;

import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;

import java.util.List;


public abstract class AggregateFunction extends UnconditionalFunction {

    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        return parameters.stream().map(Object::getClass).distinct().count() == 1;
    }
}
