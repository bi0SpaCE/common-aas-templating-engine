package eu.bi0space.aas.templating.parser;

import eu.bi0space.aas.templating.parser.ast.AdditiveExpression;
import eu.bi0space.aas.templating.parser.ast.AndExpression;
import eu.bi0space.aas.templating.parser.ast.EQ;
import eu.bi0space.aas.templating.parser.ast.GT;
import eu.bi0space.aas.templating.parser.ast.GTE;
import eu.bi0space.aas.templating.parser.ast.INTEGER;
import eu.bi0space.aas.templating.parser.ast.LT;
import eu.bi0space.aas.templating.parser.ast.LTE;
import eu.bi0space.aas.templating.parser.ast.MINUS;
import eu.bi0space.aas.templating.parser.ast.NUMBER;
import eu.bi0space.aas.templating.parser.ast.OrExpression;
import eu.bi0space.aas.templating.parser.ast.PLUS;
import eu.bi0space.aas.templating.parser.ast.RelationalExpression;
import eu.bi0space.aas.templating.parser.ast.STRING;
import eu.bi0space.aas.templating.parser.ast.TernaryExpression;
import eu.bi0space.aas.templating.parser.expression.TemplateExpression;
import eu.bi0space.aas.templating.parser.expression.function.TernaryFunction;
import eu.bi0space.aas.templating.parser.expression.function.arithmetic.Add;
import eu.bi0space.aas.templating.parser.expression.function.arithmetic.Subtract;
import eu.bi0space.aas.templating.parser.expression.function.comparison.Equal;
import eu.bi0space.aas.templating.parser.expression.function.comparison.GreaterThan;
import eu.bi0space.aas.templating.parser.expression.function.comparison.GreaterThanEqual;
import eu.bi0space.aas.templating.parser.expression.function.comparison.LessThan;
import eu.bi0space.aas.templating.parser.expression.function.comparison.LessThanEqual;
import eu.bi0space.aas.templating.parser.expression.function.logical.And;
import eu.bi0space.aas.templating.parser.expression.function.logical.Or;
import eu.bi0space.aas.templating.parser.expression.value.NumberTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.StringTemplateConstant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class TemplateExpressionParser extends Node.Visitor {

    private static final Logger LOGGER = LoggerFactory.getLogger(TemplateExpressionParser.class.getName());
    private final GrammarParser grammarParser;

    private TemplateExpression currentExpression;


    public TemplateExpressionParser(GrammarParser grammarParser) {
        this.grammarParser = grammarParser;
        grammarParser.Expression();
    }


    public TemplateExpression parseExpression() {
        Node node = grammarParser.rootNode();

        currentExpression = null;
        // This is a top-down translation of congo-cc model to ours.
        visit(node);
        return currentExpression;
    }


    private void addToCurrentExpression(TemplateExpression toAdd) {
        if (currentExpression == null) {
            currentExpression = toAdd;
        }
        else {
            currentExpression.addParameter(toAdd);
        }
    }


    public void visit(TernaryExpression node) {
        // Condition ? FirstOption : SecondOption
        //     0     1     2       3      4

        TemplateExpression previousExpression = currentExpression;

        TernaryFunction ternaryFunction = new TernaryFunction();
        currentExpression = ternaryFunction;
        visit(node.get(0));

        int size = node.size();
        if (size > 1 && size != 5) {
            throw new IllegalArgumentException("Ternary expression must have exactly 5 children.");
        }
        if (size == 5) {
            visit(node.get(2));
            visit(node.get(4));
        }

        currentExpression = previousExpression;
        addToCurrentExpression(ternaryFunction);
    }


    public void visit(OrExpression node) {
        delimitedNode(node, new Or());
    }


    public void visit(AndExpression node) {
        delimitedNode(node, new And());
    }


    public void visit(RelationalExpression node) {
        if (node.children().size() != 1 && node.children().size() != 3) {
            throw new IllegalArgumentException("RelationExpression malformed");
        }
        delimitedNode(node, toTemplateExpression(node.get(1)));
    }


    public void visit(AdditiveExpression node) {
        delimitedNode(node, toTemplateExpression(node.get(1)));
    }


    public void visit(NUMBER node) {
        addToCurrentExpression(NumberTemplateConstant.parseDouble(node.toString()));
    }


    public void visit(INTEGER node) {
        addToCurrentExpression(NumberTemplateConstant.parseInteger(node.toString()));
    }


    public void visit(STRING node) {
        addToCurrentExpression(new StringTemplateConstant(node.toString()));
    }


    private TemplateExpression toTemplateExpression(Node operator) {
        if (operator instanceof PLUS)
            return new Add();
        if (operator instanceof MINUS)
            return new Subtract();
        if (operator instanceof EQ)
            return new Equal();
        if (operator instanceof GTE)
            return new GreaterThanEqual();
        if (operator instanceof GT)
            return new GreaterThan();
        if (operator instanceof LTE)
            return new LessThanEqual();
        if (operator instanceof LT)
            return new LessThan();

        throw new IllegalArgumentException(
                "Operator %s not supported".formatted(operator));
    }


    private void delimitedNode(Node node, TemplateExpression templateExpression) {
        TemplateExpression previousExpression = currentExpression;
        currentExpression = templateExpression;

        int size = node.size();
        if (size % 2 == 0) {
            throw new IllegalArgumentException("Expression malformed. Must be <EXP> <DELIM> <EXP> <DELIM> ...");
        }

        for (int i = 0; i < size; i += 2) {
            visit(node.get(i));
        }
        currentExpression = previousExpression;
        addToCurrentExpression(templateExpression);
    }
}
