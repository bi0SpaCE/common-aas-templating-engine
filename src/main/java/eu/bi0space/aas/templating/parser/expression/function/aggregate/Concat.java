package eu.bi0space.aas.templating.parser.expression.function.aggregate;

import eu.bi0space.aas.templating.parser.expression.value.StringTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.TimeSeriesTemplateConstant;

import java.util.List;
import java.util.function.BinaryOperator;
import java.util.function.Function;


public class Concat extends AggregateFunction {

    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        return super.validate(parameters);
    }


    @Override
    protected Function<List<Double>, TemplateConstant> numberAggregateFunction() {
        return x -> new StringTemplateConstant(x.stream().reduce("", (a, b) -> a.concat(b.toString()), String::concat));
    }


    @Override
    protected BinaryOperator<TimeSeriesTemplateConstant<?>> timeSeriesAggregateFunction() {
        return null; // TODO
    }


    @Override
    protected BinaryOperator<Object> aggregateFunction() {
        return (x, y) -> x.toString().concat(y.toString());
    }

}
