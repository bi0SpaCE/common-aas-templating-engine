package eu.bi0space.aas.templating.parser;

import eu.bi0space.aas.templating.parser.ast.AdditiveExpression;
import eu.bi0space.aas.templating.parser.ast.EQ;
import eu.bi0space.aas.templating.parser.ast.INTEGER;
import eu.bi0space.aas.templating.parser.ast.KW_FALSE;
import eu.bi0space.aas.templating.parser.ast.KW_TRUE;
import eu.bi0space.aas.templating.parser.ast.MINUS;
import eu.bi0space.aas.templating.parser.ast.MultiplicativeExpression;
import eu.bi0space.aas.templating.parser.ast.NUMBER;
import eu.bi0space.aas.templating.parser.ast.PLUS;
import eu.bi0space.aas.templating.parser.ast.RelationalExpression;
import eu.bi0space.aas.templating.parser.ast.SLASH;
import eu.bi0space.aas.templating.parser.ast.STAR;
import eu.bi0space.aas.templating.parser.ast.STRING;
import eu.bi0space.aas.templating.parser.expression.value.BooleanConstant;
import eu.bi0space.aas.templating.parser.expression.value.Constant;
import eu.bi0space.aas.templating.parser.expression.value.NumberConstant;
import eu.bi0space.aas.templating.parser.expression.value.StringConstant;
import eu.bi0space.aas.templating.parser.expression.value.TimeSeriesConstant;
import org.eclipse.digitaltwin.aas4j.v3.model.Environment;

import java.util.function.BiFunction;


/**
 * Wrapper class for the CongoCC-generated parser. Provides a convenient parse() method for testing.
 */
public class TemplateInterpreter {

    private final Environment context;
    private final GrammarParser parser;


    /**
     * Create a parser with the given input string.
     */
    public TemplateInterpreter(Environment context, java.lang.String template) {
        this.context = context;
        this.parser = new GrammarParser(template);
    }


    /**
     * Parse the expression and return the result.
     */
    public Constant evaluate() {
        parser.Expression();

        Node rootNode = parser.rootNode();
        return evaluateNode(rootNode);
    }
    // FROST ExpressionParser


    private Constant evaluateNode(Node node) {
        if (node instanceof Token) {
            return evaluateToken(node);
        }
        if (node instanceof eu.bi0space.aas.templating.parser.ast.Constant c) {
            return evaluateNode(c.getFirstChild());
        }
        if (node instanceof AdditiveExpression || node instanceof MultiplicativeExpression) {
            return evaluateBinaryMath(node);
        }
        if (node instanceof RelationalExpression relationalExpression) {
            return evaluateRelational(relationalExpression);
        }

        throw new UnsupportedOperationException(java.lang.String.format("No rule for node %s", node.getClass().getSimpleName()));
    }


    private Constant evaluateRelational(RelationalExpression relationalExpression) {
        Constant leftOperand = evaluateNode(relationalExpression.getFirstChild());
        if (relationalExpression.children().size() == 1) {
            return leftOperand;
        }
        Node operator = relationalExpression.get(1);
        Constant rightOperand = evaluateNode(relationalExpression.get(1));

        //if (leftOperand instanceof BooleanValue left && rightOperand instanceof BooleanValue right) {
        //   return new BooleanValue()
        //}

        ensureEqualTypes(leftOperand, rightOperand);

        if (operator instanceof EQ) {
            return applyWithEqualOperands(((x, y) -> new BooleanConstant(x == y)), leftOperand, rightOperand);
        }
        //if (operator instanceof GTE) {
        //    return applyWithEqualOperands(((x, y) -> new BooleanValue(x >= y)), leftOperand, rightOperand);
        //}

        return null;
    }


    private Constant applyWithEqualOperands(BiFunction<Object, Object, Constant> function, Constant left, Constant right) {

        if (left instanceof NumberConstant leftNumber && right instanceof NumberConstant rightNumber) {
            return function.apply(leftNumber.value(), rightNumber.value());
        }
        if (left instanceof StringConstant leftString && right instanceof StringConstant rightString) {
            return function.apply(leftString.value(), rightString.value());
        }
        if (left instanceof SubmodelElementConstant leftSubmodelElement && right instanceof SubmodelElementConstant rightSubmodelElement) {
            return function.apply(leftSubmodelElement.value(), rightSubmodelElement.value());
        }
        if (left instanceof TimeSeriesConstant<?> leftTimeSeries && right instanceof TimeSeriesConstant<?> rightTimeSeries) {
            return function.apply(leftTimeSeries.value(), rightTimeSeries.value());
        }
        throw new UnsupportedOperationException(java.lang.String.format("No rule for operator types %s, %s", left.getClass().getSimpleName(), right.getClass().getSimpleName()));
    }


    private void ensureEqualTypes(Constant leftOperand, Constant rightOperand) {
        if (leftOperand instanceof NumberConstant && !(rightOperand instanceof NumberConstant) ||
                leftOperand instanceof BooleanConstant && !(rightOperand instanceof BooleanConstant) ||
                leftOperand instanceof StringConstant && !(rightOperand instanceof StringConstant) ||
                leftOperand instanceof SubmodelElementConstant && !(rightOperand instanceof SubmodelElementConstant) ||
                leftOperand instanceof TimeSeriesConstant<?> && !(rightOperand instanceof TimeSeriesConstant<?>)) {
            throw new IllegalArgumentException(java.lang.String.format("RelationalExpression operand types don't match: %s, %s",
                    leftOperand.getClass().getSimpleName(), rightOperand.getClass().getSimpleName()));
        }
    }


    private Constant evaluateToken(Node node) {
        if (node instanceof NUMBER || node instanceof INTEGER) {
            return new NumberConstant(Double.parseDouble(node.getSource()));
        }
        if (node instanceof STRING) {
            return new StringConstant(node.getSource());
        }
        if (node instanceof KW_TRUE) {
            return new BooleanConstant(true);
        }
        if (node instanceof KW_FALSE) {
            return new BooleanConstant(false);
        }
        throw new UnsupportedOperationException(java.lang.String.format("No rule for token %s", node.getClass().getSimpleName()));
    }


    private Constant evaluateBinaryMath(Node node) {
        Constant left = evaluateNode(node.get(0));
        Node op = node.get(1);
        Constant right = evaluateNode(node.get(2));

        if (!(left instanceof NumberConstant l) || !(right instanceof NumberConstant r)) {
            throw new IllegalArgumentException(
                    java.lang.String.format("Arithmetic expression requires numbers, got: %s, %s", left, right));
        }

        double a = l.value().doubleValue();
        double b = r.value().doubleValue();

        if (op instanceof PLUS) {
            return new NumberConstant(a + b);
        }
        if (op instanceof MINUS) {
            return new NumberConstant(a - b);
        }
        if (op instanceof STAR) {
            return new NumberConstant(a * b);
        }
        if (op instanceof SLASH) {
            return new NumberConstant(a / b);
        }

        throw new UnsupportedOperationException(
                "Unknown arithmetic operator: " + op.getClass().getSimpleName());
    }

}
