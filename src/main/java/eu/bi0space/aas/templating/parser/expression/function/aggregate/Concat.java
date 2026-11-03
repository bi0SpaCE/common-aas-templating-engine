package eu.bi0space.aas.templating.parser.expression.function.aggregate;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import eu.bi0space.aas.templating.parser.expression.value.StringValue;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.List;
import java.util.function.BinaryOperator;
import java.util.function.Function;


public class Concat extends AggregateFunction {

    @Override
    public void validate(List<Value> parameters) {
        super.validate(parameters);
    }


    @Override
    protected Function<List<Double>, Value> numberAggregateFunction() {
        return x -> new StringValue(x.stream().reduce("", (a, b) -> a.concat(b.toString()), String::concat));
    }


    @Override
    protected BinaryOperator<Object> aggregateFunction() {
        return (x, y) -> x.toString().concat(y.toString());
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
