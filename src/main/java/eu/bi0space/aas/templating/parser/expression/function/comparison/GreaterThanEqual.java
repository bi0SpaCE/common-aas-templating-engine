package eu.bi0space.aas.templating.parser.expression.function.comparison;

import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.List;


public class GreaterThanEqual extends ComparisonFunction {

    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        return super.validate(parameters) && parameters.stream().allMatch(Value::isNumber);
    }


    @Override
    protected boolean compare(TemplateConstant left, TemplateConstant right) {
        return left.asNumber().doubleValue() >= right.asNumber().doubleValue();
    }
}
