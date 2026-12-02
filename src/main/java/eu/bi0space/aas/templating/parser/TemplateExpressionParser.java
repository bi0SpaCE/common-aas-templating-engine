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

import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.model.expression.BooleanValue;
import eu.bi0space.aas.templating.model.expression.DateTimeValue;
import eu.bi0space.aas.templating.model.expression.NumberValue;
import eu.bi0space.aas.templating.model.expression.StringValue;
import eu.bi0space.aas.templating.model.expression.TemplateExpression;
import eu.bi0space.aas.templating.model.expression.TernaryFunction;
import eu.bi0space.aas.templating.model.expression.TimeSeriesValue;
import eu.bi0space.aas.templating.model.expression.function.aas.AASReferenceFunction;
import eu.bi0space.aas.templating.model.expression.function.aas.AASServiceCall;
import eu.bi0space.aas.templating.model.expression.function.logical.And;
import eu.bi0space.aas.templating.model.expression.function.logical.Or;
import eu.bi0space.aas.templating.model.expression.function.unary.NegateBoolean;
import eu.bi0space.aas.templating.model.expression.function.unary.NegateNumber;
import eu.bi0space.aas.templating.parser.ast.AASReference;
import eu.bi0space.aas.templating.parser.ast.ARRAY_INDEX;
import eu.bi0space.aas.templating.parser.ast.AdditiveExpression;
import eu.bi0space.aas.templating.parser.ast.AggregateBuiltIn;
import eu.bi0space.aas.templating.parser.ast.AndExpression;
import eu.bi0space.aas.templating.parser.ast.AttributeName;
import eu.bi0space.aas.templating.parser.ast.AttributePath;
import eu.bi0space.aas.templating.parser.ast.BANG;
import eu.bi0space.aas.templating.parser.ast.DATETIME;
import eu.bi0space.aas.templating.parser.ast.DOT;
import eu.bi0space.aas.templating.parser.ast.DateTimeBuiltIn;
import eu.bi0space.aas.templating.parser.ast.ForEach;
import eu.bi0space.aas.templating.parser.ast.FunctionCall;
import eu.bi0space.aas.templating.parser.ast.INTEGER;
import eu.bi0space.aas.templating.parser.ast.IdShort;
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
import eu.bi0space.aas.templating.parser.util.AASContextFactory;
import eu.bi0space.aas.templating.parser.util.BuiltInFunctionFactory;
import eu.bi0space.aas.templating.parser.util.OperatorExpressionFactory;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * Translates the congo-cc parse tree into a {@link TemplateExpression} tree. Every node is built bottom-up through its
 * constructor, so the shape of each expression is fixed at parse time.
 */
public class TemplateExpressionParser {

    private final Node root;

    public TemplateExpressionParser(String expressionString) {
        if (expressionString == null) {
            throw new MalformedTemplateExpressionException("Expression must not be null");
        }
        GrammarParser grammarParser = new GrammarParser(expressionString);
        try {
            grammarParser.Template();
        }
        catch (ParseException e) {
            throw new MalformedTemplateExpressionException(String.format("Invalid expression %s: %s", expressionString, e.getMessage()), e);
        }
        this.root = grammarParser.rootNode();
    }


    /**
     * Top-down translation of the congo-cc AST to the local AST, containing evaluation logic.
     *
     * @return local AST with evaluation logic
     */
    public TemplateExpression parseExpression() {
        return build(root);
    }


    private TemplateExpression build(Node node) {
        return switch (node) {
            case TernaryExpression n -> ternary(n);
            case OrExpression n -> n.size() == 1 ? build(n.getFirst()) : new Or(operands(n));
            case AndExpression n -> n.size() == 1 ? build(n.getFirst()) : new And(operands(n));
            case RelationalExpression n -> leftAssociative(n);
            case AdditiveExpression n -> leftAssociative(n);
            case MultiplicativeExpression n -> leftAssociative(n);
            case UnaryExpression n -> unary(n);
            case ServiceCall n -> serviceCall(n);
            case AASReference n -> new AASReferenceFunction(AASContextFactory.getFor(n.get(1)), attributePath(n.firstChildOfType(AttributePath.class)));
            case DateTimeBuiltIn n -> BuiltInFunctionFactory.unary(n.getFirst(), build(n.get(2)));
            case NullaryBuiltIn n -> BuiltInFunctionFactory.nullary(n.getFirst());
            case AggregateBuiltIn n -> BuiltInFunctionFactory.variadic(n.getFirst(), operands(n.get(2)));
            case TimeSeries n -> timeSeries(n);
            case FunctionCall n -> throw new UnsupportedOperationException("Custom function calls are not supported");
            case ForEach n -> throw new UnsupportedOperationException("FOREACH is not supported");
            case NUMBER n -> NumberValue.parseDouble(n.toString());
            case INTEGER n -> NumberValue.parseLong(n.toString());
            case STRING n -> new StringValue(n.toString().substring(1, n.toString().length() - 1).replace("''", "'"));
            case DATETIME n -> DateTimeValue.parseLocalDateTime(n.toString());
            case KW_TRUE n -> BooleanValue.TRUE();
            case KW_FALSE n -> BooleanValue.FALSE();
            default -> single(node);
        };
    }


    /**
     * Wrapper nodes such as {@code Expression}, {@code Constant} or {@code ( Expression )} contain exactly one
     * meaningful child.
     */
    private TemplateExpression single(Node node) {
        List<TemplateExpression> operands = operands(node);
        if (operands.size() != 1) {
            throw new MalformedTemplateExpressionException(String.format("Unexpected expression: %s", node.getSource()));
        }
        return operands.getFirst();
    }


    /**
     * Builds all children that are not punctuation (operators, parentheses, commas, ...).
     */
    private List<TemplateExpression> operands(Node node) {
        return node.children().stream()
                .filter(child -> !(child instanceof Token) || isLiteral(child))
                .map(this::build)
                .toList();
    }


    private static boolean isLiteral(Node node) {
        return node instanceof NUMBER || node instanceof INTEGER || node instanceof STRING || node instanceof DATETIME
                || node instanceof KW_TRUE || node instanceof KW_FALSE;
    }


    private TemplateExpression ternary(TernaryExpression node) {
        // Condition ? FirstOption : SecondOption
        //     0     1     2       3      4
        if (node.size() == 1) {
            return build(node.getFirst());
        }
        return new TernaryFunction(build(node.get(0)), build(node.get(2)), build(node.get(4)));
    }


    /**
     * {@code a op b op c} is built as {@code (a op b) op c}.
     */
    private TemplateExpression leftAssociative(Node node) {
        if (node.size() % 2 == 0) {
            throw new MalformedTemplateExpressionException("Expression malformed. Must be <EXP> <OP> <EXP> <OP> ...");
        }
        TemplateExpression result = build(node.getFirst());
        for (int i = 1; i < node.size(); i += 2) {
            result = OperatorExpressionFactory.getFor(node.get(i), result, build(node.get(i + 1)));
        }
        return result;
    }


    private TemplateExpression unary(UnaryExpression node) {
        if (node.size() == 1) {
            return build(node.getFirst());
        }
        Node operator = node.getFirst();
        TemplateExpression operand = build(node.getLast());
        return switch (operator) {
            case BANG b -> new NegateBoolean(operand);
            case MINUS m -> new NegateNumber(operand);
            case TILDE t -> throw new UnsupportedOperationException("Not implemented");
            default -> throw new MalformedTemplateExpressionException(String.format("UnaryExpression encountered unknown operator: %s", operator));
        };
    }


    private TemplateExpression serviceCall(ServiceCall node) {
        NamedArgumentList argumentList = node.firstChildOfType(NamedArgumentList.class);
        List<NamedArgument> argumentNodes = argumentList == null ? List.of() : argumentList.childrenOfType(NamedArgument.class);
        List<eu.bi0space.aas.templating.model.expression.function.aas.NamedArgument> arguments = argumentNodes.stream()
                // IdShort = Expression
                .map(argument -> new eu.bi0space.aas.templating.model.expression.function.aas.NamedArgument(
                        argument.getFirst().getFirst().toString(), build(argument.get(2))))
                .toList();
        AttributePath path = node.firstChildOfType(AttributePath.class);
        return new AASServiceCall(node.firstChildOfType(IdShort.class).getFirst().toString(), arguments, path == null ? null : attributePath(path));
    }


    private static eu.bi0space.aas.templating.model.expression.function.aas.AttributePath attributePath(AttributePath node) {
        // IdShortPath [ # AttributeName ]
        AttributeName attributeName = node.firstChildOfType(AttributeName.class);
        return new eu.bi0space.aas.templating.model.expression.function.aas.AttributePath(
                idShortPath(node.firstChildOfType(IdShortPath.class)),
                attributeName == null ? null : attributeName.getFirst().toString());
    }


    private static de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath idShortPath(IdShortPath node) {
        var builder = de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath.builder();
        for (Node element: node.children()) {
            switch (element) {
                case IdShort idShort -> builder.idShort(idShort.getFirst().toString());
                case ARRAY_INDEX index -> builder.index(parseArrayIndex(index.toString()));
                case DOT dot -> {
                    // separator
                }
                default -> throw new MalformedTemplateExpressionException(String.format("Unexpected idShortPath element: %s", element));
            }
        }
        return builder.build();
    }


    private static int parseArrayIndex(String arrayIndex) {
        try {
            return Integer.parseInt(arrayIndex.substring(1, arrayIndex.length() - 1));
        }
        catch (NumberFormatException e) {
            throw new MalformedTemplateExpressionException(String.format("Array index %s is out of range", arrayIndex), e);
        }
    }


    private static TimeSeriesValue timeSeries(TimeSeries node) {
        Map<Instant, Double> timeSeries = new HashMap<>();
        for (TimeSeriesItem item: node.childrenOfType(TimeSeriesItem.class)) {
            // ( DATETIME , [-] NUM )
            Instant timestamp = DateTimeValue.parseLocalDateTime(item.get(1).toString()).value();
            double sample = Double.parseDouble(item.get(item.size() - 2).toString());
            if (timeSeries.put(timestamp, item.get(3) instanceof MINUS ? -sample : sample) != null) {
                throw new MalformedTemplateExpressionException(String.format("Duplicate timestamp %s in time series", timestamp));
            }
        }
        return new TimeSeriesValue(timeSeries);
    }
}
