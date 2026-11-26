/*
 * Copyright (c) 2024 Fraunhofer IOSB, eine rechtlich nicht selbstaendige
 * Einrichtung der Fraunhofer-Gesellschaft zur Foerderung der angewandten
 * Forschung e.V.
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package eu.bi0space.aas.templating.parser;

import static eu.bi0space.aas.templating.parser.util.OperatorExpressionFactory.getFor;
import static java.util.Optional.ofNullable;

import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.model.expression.TemplateExpression;
import eu.bi0space.aas.templating.model.expression.function.Function;
import eu.bi0space.aas.templating.model.expression.function.NamedArgumentFunction;
import eu.bi0space.aas.templating.model.expression.function.TernaryFunction;
import eu.bi0space.aas.templating.model.expression.function.aas.AASReferenceFunction;
import eu.bi0space.aas.templating.model.expression.function.aas.AASServiceCall;
import eu.bi0space.aas.templating.model.expression.function.logical.And;
import eu.bi0space.aas.templating.model.expression.function.logical.Or;
import eu.bi0space.aas.templating.model.expression.function.unary.NegateBoolean;
import eu.bi0space.aas.templating.model.expression.function.unary.NegateNumber;
import eu.bi0space.aas.templating.model.expression.value.BooleanValue;
import eu.bi0space.aas.templating.model.expression.value.DateTimeValue;
import eu.bi0space.aas.templating.model.expression.value.NumberValue;
import eu.bi0space.aas.templating.model.expression.value.StringValue;
import eu.bi0space.aas.templating.parser.ast.AASReference;
import eu.bi0space.aas.templating.parser.ast.ARRAY_INDEX;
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
import eu.bi0space.aas.templating.parser.ast.NamedArgumentList;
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
import eu.bi0space.aas.templating.parser.combiner.AttributePathCombiner;
import eu.bi0space.aas.templating.parser.combiner.IdShortPathCombiner;
import eu.bi0space.aas.templating.parser.combiner.TimeSeriesCombiner;
import eu.bi0space.aas.templating.parser.util.AASContextFactory;
import eu.bi0space.aas.templating.parser.util.BuiltInFunctionFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;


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
        if (node.size() == 1) {
            visit(node.getFirst());
            return;
        }

        baitAndSwitch(new TernaryFunction(), node.childrenOfType(OrExpression.class));
    }


    public void visit(OrExpression node) {
        if (node.size() == 1) {
            visit(node.getFirst());
            return;
        }
        delimitedNode(node, new Or());
    }


    public void visit(AndExpression node) {
        if (node.size() == 1) {
            visit(node.getFirst());
            return;
        }
        delimitedNode(node, new And());
    }


    public void visit(RelationalExpression node) {
        if (node.size() == 1) {
            visit(node.getFirst());
            return;
        }
        if (node.size() != 3) {
            throw new MalformedTemplateExpressionException("RelationExpression malformed. Can only have one or two operands");
        }
        else {
            delimitedNode(node, getFor(node.get(1)));
        }
    }


    public void visit(AdditiveExpression node) {
        stepDown(node);
    }


    public void visit(MultiplicativeExpression node) {
        stepDown(node);
    }


    private void stepDown(Node node) {
        List<Node> children = node.children();

        if (node.size() == 1) {
            visit(node.getFirst());
        }
        else {
            calcRec(children.subList(0, children.size() - 2), children.get(children.size() - 2), children.getLast());
        }
    }


    private void calcRec(List<Node> left, Node operator, Node right) {
        TemplateExpression templateExpression = getFor(operator);

        TemplateExpression previousExpression = currentExpression;
        currentExpression = templateExpression;

        if (left.size() > 1) {
            calcRec(left.subList(0, left.size() - 2), left.get(left.size() - 2), left.getLast());
        }
        else {
            visit(left.getFirst());
        }
        visit(right);

        currentExpression = previousExpression;
        addToCurrentExpression(templateExpression);
    }


    public void visit(UnaryExpression node) {
        if (node.size() == 1) {
            visit(node.getFirstChild());
            return;
        }
        else if (node.size() != 2) {
            throw new MalformedTemplateExpressionException("UnaryExpression malformed. Must be <!|-|~> <EXP>");
        }

        if (node.getFirstChild() instanceof BANG) {
            baitAndSwitch(new NegateBoolean(), node.getLastChild());
        }
        else if (node.getFirstChild() instanceof MINUS) {
            baitAndSwitch(new NegateNumber(), node.getLastChild());
        }
        else if (node.getFirstChild() instanceof TILDE) {
            throw new UnsupportedOperationException("Not implemented");
        }
        else {
            throw new MalformedTemplateExpressionException(String.format("UnaryExpression encountered unknown operator: %s", node.get(1).toString()));
        }
    }


    public void visit(ServiceCall node) {
        List<Node> toVisit = new ArrayList<>();
        toVisit.add(node.firstChildOfType(IDENTIFIER.class));
        ofNullable(node.firstChildOfType(NamedArgumentList.class)).map(toVisit::add);
        ofNullable(node.firstChildOfType(AttributePath.class)).map(toVisit::add);

        baitAndSwitch(new AASServiceCall(), toVisit);
    }


    public void visit(AASReference node) {
        baitAndSwitch(new AASReferenceFunction(), List.of(AASContextFactory.getFor(node.get(1))), node.childrenOfType(AttributePath.class));
    }


    public void visit(FunctionCall node) {
        throw new UnsupportedOperationException("Don't remember what this was for...");
    }


    public void visit(ARRAY_INDEX node) {
        addToCurrentExpression(NumberValue.parseInt(node.toString().substring(1, node.toString().length() - 1)));
    }


    public void visit(DateTimeBuiltIn node) {
        baitAndSwitch(BuiltInFunctionFactory.getFor(node.getFirst()), node.get(2));
    }


    public void visit(NullaryBuiltIn node) {
        // FUN (  )
        //  0  1  2
        Function builtInNullaryFunction = BuiltInFunctionFactory.getFor(node.getFirst());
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
        if (node.size() > 2) {
            visit(node.get(2));
        }
        currentExpression = previousExpression;
        addToCurrentExpression(attributePathCombiner);
    }


    public void visit(IdShortPath node) {
        if (node.size() == 1) {
            delimitedNode(node, new IdShortPathCombiner());
        }
        else {
            delimitedNode(node, getFor(node.get(1)));
        }
    }


    public void visit(TimeSeries node) {
        TemplateExpression previousExpression = currentExpression;

        TimeSeriesCombiner timeSeriesCombiner = new TimeSeriesCombiner();
        currentExpression = timeSeriesCombiner;
        node.forEach(this::visit);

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
        if (node.size() % 2 == 0) {
            throw new MalformedTemplateExpressionException("Expression malformed. Must be <EXP> <DELIM> <EXP> <DELIM> ...");
        }
        baitAndSwitch(templateExpression, IntStream.range(0, node.size()).filter(n -> n % 2 == 0).mapToObj(node::get).toList());
    }


    private void baitAndSwitch(TemplateExpression expression, Node toVisit) {
        baitAndSwitch(expression, List.of(toVisit));
    }


    private void baitAndSwitch(TemplateExpression expression, List<? extends Node> toVisit) {
        baitAndSwitch(expression, List.of(), toVisit);
    }


    private void baitAndSwitch(TemplateExpression expression, List<TemplateExpression> visitedToAdd, List<? extends Node> toVisit) {
        TemplateExpression previousExpression = currentExpression;
        currentExpression = expression;

        visitedToAdd.forEach(this::addToCurrentExpression);
        toVisit.forEach(this::visit);

        currentExpression = previousExpression;
        addToCurrentExpression(expression);
    }

}
