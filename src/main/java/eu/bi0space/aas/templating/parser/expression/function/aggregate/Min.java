package eu.bi0space.aas.templating.parser.expression.function.aggregate;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import eu.bi0space.aas.templating.parser.expression.value.NumberValue;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.BinaryOperator;
import java.util.function.Function;


public class Min extends AggregateFunction {

    @Override
    public void validate(List<Value> parameters) {
        super.validate(parameters);
        if (parameters.stream().map(Object::getClass).distinct().count() != 1 ||
                (!parameters.get(0).isNumber() && !parameters.get(0).isDateTime())) {
            doThrow(parameters);
        }
    }


    @Override
    protected Function<List<Double>, Value> numberAggregateFunction() {
        return x -> new NumberValue(x.stream().reduce(Math::min).orElseThrow());
    }


    @Override
    protected BinaryOperator<LocalDateTime> localDateTimeAggregateFunction() {
        return (x, y) -> x.isBefore(y) ? x : y;
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
