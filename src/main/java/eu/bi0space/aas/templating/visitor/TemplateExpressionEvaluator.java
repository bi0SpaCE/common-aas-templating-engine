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
package eu.bi0space.aas.templating.visitor;

import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.model.expression.BinaryFunction;
import eu.bi0space.aas.templating.model.expression.BooleanValue;
import eu.bi0space.aas.templating.model.expression.ContextFunction;
import eu.bi0space.aas.templating.model.expression.Function;
import eu.bi0space.aas.templating.model.expression.NullaryFunction;
import eu.bi0space.aas.templating.model.expression.TemplateExpression;
import eu.bi0space.aas.templating.model.expression.TernaryFunction;
import eu.bi0space.aas.templating.model.expression.UnaryFunction;
import eu.bi0space.aas.templating.model.expression.Value;
import eu.bi0space.aas.templating.model.expression.VariadicFunction;
import eu.bi0space.aas.templating.model.expression.function.logical.LogicalFunction;
import java.util.ArrayList;
import java.util.List;


/**
 * Evaluates a {@link TemplateExpression} tree against an {@link EvaluationContext}.
 *
 * <p>Each function shape is handled in its own small method, which keeps every method far below the JIT limit for
 * hot methods (8000 bytes of bytecode).
 */
public class TemplateExpressionEvaluator {

    private final EvaluationContext context;

    public TemplateExpressionEvaluator(EvaluationContext context) {
        this.context = context;
    }


    /**
     * Evaluates an expression.
     *
     * @param expr the expression
     * @return the resulting value
     * @throws EnvironmentCommunicationException if the environment cannot be reached
     */
    public Value evaluate(TemplateExpression expr) throws EnvironmentCommunicationException {
        return switch (expr) {
            case Value value -> value;
            case Function function -> apply(function);
        };
    }


    private Value apply(Function function) throws EnvironmentCommunicationException {
        return switch (function) {
            case NullaryFunction f -> f.apply();
            case UnaryFunction f -> f.apply(evaluate(f.operand()));
            case BinaryFunction f -> f.apply(evaluate(f.left()), evaluate(f.right()));
            case LogicalFunction f -> logical(f);
            case VariadicFunction f -> f.apply(evaluateAll(f.arguments()));
            case ContextFunction f -> f.apply(context, evaluateAll(f.children()));
            case TernaryFunction f -> ternary(f);
        };
    }


    private Value ternary(TernaryFunction function) throws EnvironmentCommunicationException {
        Value condition = evaluate(function.condition());
        if (!(condition instanceof BooleanValue(Boolean selectFirst))) {
            throw new MalformedTemplateExpressionException(String.format("Ternary condition must be a boolean, but was %s", condition));
        }
        return evaluate(selectFirst ? function.firstOption() : function.secondOption());
    }


    /**
     * Evaluates and/or lazily: arguments after the decisive one are not evaluated.
     */
    private Value logical(LogicalFunction function) throws EnvironmentCommunicationException {
        for (TemplateExpression argument: function.arguments()) {
            Value value = evaluate(argument);
            if (!(value instanceof BooleanValue(Boolean b))) {
                throw function.unsupported(List.of(value));
            }
            if (b == function.decisive()) {
                return value;
            }
        }
        return new BooleanValue(!function.decisive());
    }


    private List<Value> evaluateAll(List<TemplateExpression> expressions) throws EnvironmentCommunicationException {
        List<Value> values = new ArrayList<>(expressions.size());
        for (TemplateExpression expression: expressions) {
            values.add(evaluate(expression));
        }
        return values;
    }
}
