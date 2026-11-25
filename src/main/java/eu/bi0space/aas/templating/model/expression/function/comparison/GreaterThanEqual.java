package eu.bi0space.aas.templating.model.expression.function.comparison;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.model.expression.value.Value;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;

import java.util.List;


public class GreaterThanEqual extends ComparisonFunction {

    @Override
    public void validate(List<Value> parameters) {
        super.validate(parameters);
        if ((!parameters.stream().allMatch(Value::isNumber) && !parameters.stream().allMatch(Value::isInstant))) {
            doThrow(parameters);
        }
    }


    @Override
    protected boolean compare(Value left, Value right) {
        if (left.isNumber()) {
            return left.asNumber().doubleValue() >= right.asNumber().doubleValue();
        }
        else {
            return left.asInstant().isAfter(right.asInstant()) || left.asInstant().equals(right.asInstant());
        }
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
