package eu.bi0space.aas.templating.parser.expression.function.nullary;

import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;

import java.util.List;


public abstract class NullaryFunction extends UnconditionalFunction {

    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        return parameters.isEmpty();
    }
}
