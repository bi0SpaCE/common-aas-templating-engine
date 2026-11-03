package eu.bi0space.aas.templating.parser.expression.function.aggregate;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import eu.bi0space.aas.templating.parser.expression.value.NumberValue;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.List;
import java.util.function.Function;


public class Avg extends AggregateFunction {

    @Override
    public void validate(List<Value> parameters) {
        super.validate(parameters);
        if (parameters.stream().map(Object::getClass).distinct().count() != 1 ||
                !parameters.get(0).isNumber()) {
            doThrow(parameters);
        }
    }


    @Override
    protected Function<List<Double>, Value> numberAggregateFunction() {
        return x -> new NumberValue(x.stream().reduce(Double::sum).map(n -> n / x.size()).orElseThrow());
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
