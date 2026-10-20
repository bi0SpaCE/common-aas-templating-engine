package eu.bi0space.aas.templating.parser.util;

import eu.bi0space.aas.templating.parser.Node;
import eu.bi0space.aas.templating.parser.ast.BIF_AVG;
import eu.bi0space.aas.templating.parser.ast.BIF_CONCAT;
import eu.bi0space.aas.templating.parser.ast.BIF_DAY;
import eu.bi0space.aas.templating.parser.ast.BIF_HOURS;
import eu.bi0space.aas.templating.parser.ast.BIF_ID;
import eu.bi0space.aas.templating.parser.ast.BIF_INTEGRAL;
import eu.bi0space.aas.templating.parser.ast.BIF_MAX;
import eu.bi0space.aas.templating.parser.ast.BIF_MIN;
import eu.bi0space.aas.templating.parser.ast.BIF_MINUTES;
import eu.bi0space.aas.templating.parser.ast.BIF_MONTH;
import eu.bi0space.aas.templating.parser.ast.BIF_NOW;
import eu.bi0space.aas.templating.parser.ast.BIF_SECONDS;
import eu.bi0space.aas.templating.parser.ast.BIF_YEAR;
import eu.bi0space.aas.templating.parser.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.parser.expression.function.Function;
import eu.bi0space.aas.templating.parser.expression.function.aggregate.Avg;
import eu.bi0space.aas.templating.parser.expression.function.aggregate.Concat;
import eu.bi0space.aas.templating.parser.expression.function.aggregate.Integral;
import eu.bi0space.aas.templating.parser.expression.function.aggregate.Max;
import eu.bi0space.aas.templating.parser.expression.function.aggregate.Min;
import eu.bi0space.aas.templating.parser.expression.function.datetime.Day;
import eu.bi0space.aas.templating.parser.expression.function.datetime.Hours;
import eu.bi0space.aas.templating.parser.expression.function.datetime.Minutes;
import eu.bi0space.aas.templating.parser.expression.function.datetime.Month;
import eu.bi0space.aas.templating.parser.expression.function.datetime.Seconds;
import eu.bi0space.aas.templating.parser.expression.function.datetime.Year;
import eu.bi0space.aas.templating.parser.expression.function.nullary.Id;
import eu.bi0space.aas.templating.parser.expression.function.nullary.Now;

import java.util.Map;
import java.util.function.Supplier;


/**
 * Note: This factory returns valid template expressions only for (>1)-ary functions.
 */
public class BuiltInFunctionFactory {

    private static final Map<Class<? extends Node>, Supplier<Function>> FACTORIES =
            Map.ofEntries(
                    Map.entry(BIF_YEAR.class, Year::new),
                    Map.entry(BIF_MONTH.class, Month::new),
                    Map.entry(BIF_DAY.class, Day::new),
                    Map.entry(BIF_HOURS.class, Hours::new),
                    Map.entry(BIF_MINUTES.class, Minutes::new),
                    Map.entry(BIF_SECONDS.class, Seconds::new),
                    Map.entry(BIF_NOW.class, Now::new),
                    Map.entry(BIF_ID.class, Id::new),
                    Map.entry(BIF_MIN.class, Min::new),
                    Map.entry(BIF_MAX.class, Max::new),
                    Map.entry(BIF_AVG.class, Avg::new),
                    Map.entry(BIF_INTEGRAL.class, Integral::new),
                    Map.entry(BIF_CONCAT.class, Concat::new));


    private BuiltInFunctionFactory() {
    }


    public static Function getFor(Node operator) {
        Supplier<Function> factory = FACTORIES.get(operator.getClass());
        if (factory == null) {
            throw new MalformedTemplateExpressionException(
                    "Built-in function %s not supported".formatted(operator));
        }
        return factory.get();
    }
}
