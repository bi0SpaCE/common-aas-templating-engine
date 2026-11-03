package eu.bi0space.aas.templating.parser.expression.function.comparison;

import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.List;


public class GreaterThanEqual extends ComparisonFunction {

    @Override
    protected void validate(List<Value> parameters) {
        super.validate(parameters);
        if ((!parameters.stream().allMatch(Value::isNumber) && !parameters.stream().allMatch(Value::isDateTime))) {
            doThrow(parameters);
        }
    }


    @Override
    protected boolean compare(Value left, Value right) {
        if (left.isNumber()) {
            return left.asNumber().doubleValue() >= right.asNumber().doubleValue();
        }
        else {
            return left.asLocalDateTime().isAfter(right.asLocalDateTime()) || left.asLocalDateTime().isEqual(right.asLocalDateTime());
        }
    }


    @Override
    public void accept(TemplateExpressionVisitor v) {
        v.visit(this);
    }
}
