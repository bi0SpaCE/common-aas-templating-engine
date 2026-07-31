package eu.bi0space.aas.templating.parser.expression.function.aggregate;

import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;

import java.util.List;
import java.util.function.Function;


public class Interval extends AggregateFunction {

    @Override
    protected Function<List<Double>, TemplateConstant> numberAggregateFunction() {
        // TODO what does interval do again
        throw new UnsupportedOperationException("Interval not supported");
    }

}
