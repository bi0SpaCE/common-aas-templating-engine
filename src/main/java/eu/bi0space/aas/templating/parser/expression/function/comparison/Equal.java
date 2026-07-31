package eu.bi0space.aas.templating.parser.expression.function.comparison;

import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;


public class Equal extends ComparisonFunction {

    @Override
    protected boolean compare(TemplateConstant left, TemplateConstant right) {
        return left.equals(right);
    }
}
