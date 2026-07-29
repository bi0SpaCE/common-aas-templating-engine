package eu.bi0space.aas.templating.parser.expression.function.nullary;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.Constant;
import eu.bi0space.aas.templating.parser.expression.value.DateTimeConstant;

import java.time.LocalDateTime;
import java.util.List;


public class Now extends NullaryFunction {
    @Override
    protected DateTimeConstant eval(EvaluationContext context, List<Constant> parameters) {
        return new DateTimeConstant(LocalDateTime.now());
    }
}
