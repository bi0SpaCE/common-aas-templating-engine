package eu.bi0space.aas.templating.parser.expression.function.aggregate;

import eu.bi0space.aas.templating.parser.expression.value.NumberTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.BinaryOperator;
import java.util.function.Function;


public class Min extends AggregateFunction {

    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        return super.validate(parameters) &&
                parameters.stream().map(Object::getClass).distinct().count() == 1 &&
                (parameters.get(0).isNumber() || parameters.get(0).isDateTime());
    }


    @Override
    protected Function<List<Double>, TemplateConstant> numberAggregateFunction() {
        return x -> new NumberTemplateConstant(x.stream().reduce(Math::min).orElseThrow());
    }


    @Override
    protected BinaryOperator<LocalDateTime> localDateTimeAggregateFunction() {
        return (x, y) -> x.isBefore(y) ? x : y;
    }
}
