package eu.bi0space.aas.templating.parser.util;

import eu.bi0space.aas.templating.parser.Node;
import eu.bi0space.aas.templating.parser.ast.DOT;
import eu.bi0space.aas.templating.parser.ast.EQ;
import eu.bi0space.aas.templating.parser.ast.GT;
import eu.bi0space.aas.templating.parser.ast.GTE;
import eu.bi0space.aas.templating.parser.ast.LT;
import eu.bi0space.aas.templating.parser.ast.LTE;
import eu.bi0space.aas.templating.parser.ast.MINUS;
import eu.bi0space.aas.templating.parser.ast.PCT;
import eu.bi0space.aas.templating.parser.ast.PLUS;
import eu.bi0space.aas.templating.parser.ast.SLASH;
import eu.bi0space.aas.templating.parser.ast.STAR;
import eu.bi0space.aas.templating.parser.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.parser.expression.TemplateExpression;
import eu.bi0space.aas.templating.parser.expression.function.arithmetic.Add;
import eu.bi0space.aas.templating.parser.expression.function.arithmetic.Divide;
import eu.bi0space.aas.templating.parser.expression.function.arithmetic.Modulo;
import eu.bi0space.aas.templating.parser.expression.function.arithmetic.Multiply;
import eu.bi0space.aas.templating.parser.expression.function.arithmetic.Subtract;
import eu.bi0space.aas.templating.parser.expression.function.combiner.IdShortPathCombiner;
import eu.bi0space.aas.templating.parser.expression.function.comparison.Equal;
import eu.bi0space.aas.templating.parser.expression.function.comparison.GreaterThan;
import eu.bi0space.aas.templating.parser.expression.function.comparison.GreaterThanEqual;
import eu.bi0space.aas.templating.parser.expression.function.comparison.LessThan;
import eu.bi0space.aas.templating.parser.expression.function.comparison.LessThanEqual;

import java.util.Map;
import java.util.function.Supplier;


/**
 * Note: This factory returns valid template expressions only for (>1)-ary functions.
 */
public class OperatorExpressionFactory {

    private static final Map<Class<? extends Node>, Supplier<TemplateExpression>> FACTORIES =
            Map.ofEntries(
                    Map.entry(EQ.class, Equal::new),
                    Map.entry(GTE.class, GreaterThanEqual::new),
                    Map.entry(GT.class, GreaterThan::new),
                    Map.entry(LTE.class, LessThanEqual::new),
                    Map.entry(LT.class, LessThan::new),
                    Map.entry(PLUS.class, Add::new),
                    Map.entry(MINUS.class, Subtract::new),
                    Map.entry(STAR.class, Multiply::new),
                    Map.entry(SLASH.class, Divide::new),
                    Map.entry(PCT.class, Modulo::new),
                    Map.entry(DOT.class, IdShortPathCombiner::new));


    private OperatorExpressionFactory() {
    }


    public static TemplateExpression getFor(Node operator) {
        Supplier<TemplateExpression> factory = FACTORIES.get(operator.getClass());
        if (factory == null) {
            throw new MalformedTemplateExpressionException(
                    "Operator %s not supported".formatted(operator));
        }
        return factory.get();
    }
}
