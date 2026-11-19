package eu.bi0space.aas.templating.parser;

import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.parser.ast.AASReference;
import eu.bi0space.aas.templating.parser.ast.AdditiveExpression;
import eu.bi0space.aas.templating.parser.ast.AggregateBuiltIn;
import eu.bi0space.aas.templating.parser.ast.AndExpression;
import eu.bi0space.aas.templating.parser.ast.AttributePath;
import eu.bi0space.aas.templating.parser.ast.BANG;
import eu.bi0space.aas.templating.parser.ast.DATETIME;
import eu.bi0space.aas.templating.parser.ast.DateTimeBuiltIn;
import eu.bi0space.aas.templating.parser.ast.FunctionCall;
import eu.bi0space.aas.templating.parser.ast.IDENTIFIER;
import eu.bi0space.aas.templating.parser.ast.INTEGER;
import eu.bi0space.aas.templating.parser.ast.IdShortPath;
import eu.bi0space.aas.templating.parser.ast.KW_FALSE;
import eu.bi0space.aas.templating.parser.ast.KW_TRUE;
import eu.bi0space.aas.templating.parser.ast.MINUS;
import eu.bi0space.aas.templating.parser.ast.MultiplicativeExpression;
import eu.bi0space.aas.templating.parser.ast.NUMBER;
import eu.bi0space.aas.templating.parser.ast.NamedArgument;
import eu.bi0space.aas.templating.parser.ast.NullaryBuiltIn;
import eu.bi0space.aas.templating.parser.ast.OrExpression;
import eu.bi0space.aas.templating.parser.ast.RelationalExpression;
import eu.bi0space.aas.templating.parser.ast.STRING;
import eu.bi0space.aas.templating.parser.ast.ServiceCall;
import eu.bi0space.aas.templating.parser.ast.TILDE;
import eu.bi0space.aas.templating.parser.ast.TernaryExpression;
import eu.bi0space.aas.templating.parser.ast.TimeSeries;
import eu.bi0space.aas.templating.parser.ast.TimeSeriesItem;
import eu.bi0space.aas.templating.parser.ast.UnaryExpression;
import eu.bi0space.aas.templating.parser.expression.TemplateExpression;
import eu.bi0space.aas.templating.parser.expression.function.Function;
import eu.bi0space.aas.templating.parser.expression.function.NamedArgumentFunction;
import eu.bi0space.aas.templating.parser.expression.function.TernaryFunction;
import eu.bi0space.aas.templating.parser.expression.function.aas.AASReferenceFunction;
import eu.bi0space.aas.templating.parser.expression.function.aas.AASServiceCall;
import eu.bi0space.aas.templating.parser.expression.function.combiner.AttributePathCombiner;
import eu.bi0space.aas.templating.parser.expression.function.combiner.TimeSeriesCombiner;
import eu.bi0space.aas.templating.parser.expression.function.logical.And;
import eu.bi0space.aas.templating.parser.expression.function.logical.Or;
import eu.bi0space.aas.templating.parser.expression.function.unary.NegateBoolean;
import eu.bi0space.aas.templating.parser.expression.function.unary.NegateNumber;
import eu.bi0space.aas.templating.parser.expression.value.BooleanValue;
import eu.bi0space.aas.templating.parser.expression.value.DateTimeValue;
import eu.bi0space.aas.templating.parser.expression.value.NumberValue;
import eu.bi0space.aas.templating.parser.expression.value.StringValue;
import eu.bi0space.aas.templating.parser.util.AASContextFactory;
import eu.bi0space.aas.templating.parser.util.BuiltInFunctionFactory;

import java.util.List;

import static eu.bi0space.aas.templating.parser.util.OperatorExpressionFactory.getFor;


public class TemplateExpressionParser extends Node.Visitor {

    private final GrammarParser grammarParser;

    private TemplateExpression currentExpression;

    public TemplateExpressionParser(String expressionString) {
        this.grammarParser = new GrammarParser(expressionString);
        grammarParser.Expression();
    }

    /**
     * Top-down translation of the congo-cc AST to the local AST, containing evaluation logic.
     *
     * @return local AST with evaluation logic
     */
    public TemplateExpression parseExpression() {
        Node node = grammarParser.rootNode();

        currentExpression = null;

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
            throw new MalformedTemplateExpressionException("Ternary expression must have exactly 5 children.");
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
            throw new MalformedTemplateExpressionException("RelationExpression malformed. Can only have one or two operands");
        }
        delimitedNode(node, getFor(node.get(1)));
    }

    public void visit(AdditiveExpression node) {
        stepDown(node);
    }

    public void visit(MultiplicativeExpression node) {
        stepDown(node);
    }

    private void stepDown(Node node) {
        List<Node> children = node.children();
        calcRec(children.subList(0, children.size() - 2), children.get(children.size() - 2), children.get(children.size() - 1));
    }

    private void calcRec(List<Node> left, Node operator, Node right) {
        TemplateExpression templateExpression = getFor(operator);

        TemplateExpression previousExpression = currentExpression;
        currentExpression = templateExpression;

        if (left.size() > 1) {
            calcRec(left.subList(0, left.size() - 2), left.get(left.size() - 2), left.get(left.size() - 1));
        }
        else {
            visit(left.get(0));
        }
        visit(right);

        currentExpression = previousExpression;
        addToCurrentExpression(templateExpression);
    }

    public void visit(UnaryExpression node) {
        if (node.children().size() == 1) {
            visit(node.getFirstChild());
            return;
        }
        else if (node.children().size() != 2) {
            throw new MalformedTemplateExpressionException("UnaryExpression malformed. Must be <!|-|~> <EXP>");
        }

        TemplateExpression previousExpression = currentExpression;
        TemplateExpression unaryExpression;
        if (node.getFirstChild() instanceof BANG) {
            unaryExpression = new NegateBoolean();
        }
        else if (node.getFirstChild() instanceof MINUS) {
            unaryExpression = new NegateNumber();
        }
        else if (node.getFirstChild() instanceof TILDE) {
            throw new UnsupportedOperationException("Not implemented");
        }
        else {
            throw new MalformedTemplateExpressionException(String.format("UnaryExpression encountered unknown operator: %s", node.get(1).toString()));
        }
        currentExpression = unaryExpression;
        visit(node.getLastChild());

        currentExpression = previousExpression;
        addToCurrentExpression(unaryExpression);
    }

    public void visit(ServiceCall node) {
        // ${service: identifier ( NamedArgumentList ) : AttributePath }
        //     0          1      2        3          4 5     6         7
        // ${service: identifier ( ) : AttributePath }
        //     0          1      2 3 4      5        6
        // ${service: identifier ( ) }
        //     0          1      2 3 4
        int nChildren = node.children().size();

        TemplateExpression previousExpression = currentExpression;

        AASServiceCall aasServiceCall = new AASServiceCall();
        currentExpression = aasServiceCall;

        // Identifier
        visit(node.get(1));

        int i = 3;
        while (node.get(i) instanceof NamedArgument namedArgument) {
            visit(namedArgument);
            i++;
        }

        if (node.get(nChildren - 2) instanceof AttributePath attributePath) {
            visit(attributePath);
        }

        currentExpression = previousExpression;
        addToCurrentExpression(aasServiceCall);
    }

    public void visit(AASReference node) {
        // ${ context : AttributePath }
        //  0    1    2       3       4
        TemplateExpression previousExpression = currentExpression;

        AASReferenceFunction aasReferenceFunction = new AASReferenceFunction();
        currentExpression = aasReferenceFunction;

        addToCurrentExpression(AASContextFactory.getFor(node.get(1)));
        visit(node.get(3));

        currentExpression = previousExpression;
        addToCurrentExpression(aasReferenceFunction);
    }

    public void visit(FunctionCall node) {
        throw new UnsupportedOperationException("Don't remember what this was for...");
    }

    public void visit(DateTimeBuiltIn node) {
        // FUN ( EXP )
        //  0  1  2  3
        TemplateExpression previousExpression = currentExpression;

        Function builtInDateTimeFunction = BuiltInFunctionFactory.getFor(node.get(0));
        currentExpression = builtInDateTimeFunction;

        visit(node.get(2));

        currentExpression = previousExpression;
        addToCurrentExpression(builtInDateTimeFunction);
    }

    public void visit(NullaryBuiltIn node) {
        // FUN (  )
        //  0  1  2
        Function builtInNullaryFunction = BuiltInFunctionFactory.getFor(node.get(0));
        addToCurrentExpression(builtInNullaryFunction);
    }

    public void visit(AggregateBuiltIn node) {
        // FUN ( EXP )
        //  0  1  2  3
        TemplateExpression previousExpression = currentExpression;

        Function builtInAggregateFunction = BuiltInFunctionFactory.getFor(node.get(0));
        currentExpression = builtInAggregateFunction;

        visit(node.get(2));

        currentExpression = previousExpression;
        addToCurrentExpression(builtInAggregateFunction);
    }

    public void visit(NamedArgument node) {
        TemplateExpression previousExpression = currentExpression;

        NamedArgumentFunction namedArgumentFunction = new NamedArgumentFunction();
        currentExpression = namedArgumentFunction;

        visit(node.get(0));
        visit(node.get(2));

        currentExpression = previousExpression;
        addToCurrentExpression(namedArgumentFunction);
    }

    public void visit(AttributePath node) {
        TemplateExpression previousExpression = currentExpression;

        AttributePathCombiner attributePathCombiner = new AttributePathCombiner();
        currentExpression = attributePathCombiner;
        visit(node.get(0));
        visit(node.get(2));
        currentExpression = previousExpression;
        addToCurrentExpression(attributePathCombiner);
    }

    public void visit(IdShortPath node) {
        delimitedNode(node, getFor(node.get(1)));
    }

    public void visit(TimeSeries node) {
        TemplateExpression previousExpression = currentExpression;

        TimeSeriesCombiner timeSeriesCombiner = new TimeSeriesCombiner();
        currentExpression = timeSeriesCombiner;
        for (Node child: node.children()) {
            visit(child);
        }

        currentExpression = previousExpression;
        addToCurrentExpression(timeSeriesCombiner);

    }

    public void visit(TimeSeriesItem node) {
        // ( INT , NUM )
        // 0  1  2  3  4
        visit(node.get(1));
        visit(node.get(3));
    }

    public void visit(NUMBER node) {
        addToCurrentExpression(NumberValue.parseDouble(node.toString()));
    }

    public void visit(INTEGER node) {
        addToCurrentExpression(NumberValue.parseLong(node.toString()));
    }

    public void visit(STRING node) {
        addToCurrentExpression(new StringValue(node.toString().substring(1, node.toString().length() - 1)));
    }

    public void visit(DATETIME node) {
        addToCurrentExpression(DateTimeValue.parseLocalDateTime(node.toString()));
    }

    public void visit(IDENTIFIER node) {
        addToCurrentExpression(new StringValue(node.toString()));
    }

    public void visit(KW_FALSE node) {
        addToCurrentExpression(BooleanValue.FALSE());
    }

    public void visit(KW_TRUE node) {
        addToCurrentExpression(BooleanValue.TRUE());
    }

    private void delimitedNode(Node node, TemplateExpression templateExpression) {
        TemplateExpression previousExpression = currentExpression;
        currentExpression = templateExpression;

        int size = node.size();
        if (size % 2 == 0) {
            throw new MalformedTemplateExpressionException("Expression malformed. Must be <EXP> <DELIM> <EXP> <DELIM> ...");
        }

        for (int i = 0; i < size; i += 2) {
            visit(node.get(i));
        }
        currentExpression = previousExpression;
        addToCurrentExpression(templateExpression);
    }
}
