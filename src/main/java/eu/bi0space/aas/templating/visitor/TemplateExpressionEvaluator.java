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
import eu.bi0space.aas.templating.model.expression.TemplateExpression;
import eu.bi0space.aas.templating.model.expression.function.NamedArgumentFunction;
import eu.bi0space.aas.templating.model.expression.function.TernaryFunction;
import eu.bi0space.aas.templating.model.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.model.expression.value.StringValue;
import eu.bi0space.aas.templating.model.expression.value.Value;
import eu.bi0space.aas.templating.model.expression.value.internal.aas.NamedArgumentValue;

import java.util.ArrayList;
import java.util.List;


/**
 * Evaluates a {@link TemplateExpression} tree against an {@link EvaluationContext}.
 */
public class TemplateExpressionEvaluator implements TemplateExpressionVisitor<Value> {

    private final EvaluationContext context;

    public TemplateExpressionEvaluator(EvaluationContext context) {
        this.context = context;
    }


    @Override
    public Value visit(TemplateExpression expr) throws EnvironmentCommunicationException {
        throw new UnsupportedOperationException(String.format("%s cannot be evaluated", expr.getClass().getSimpleName()));
    }


    @Override
    public Value visit(Value expr) {
        return expr;
    }


    @Override
    public Value visit(UnconditionalFunction expr) throws EnvironmentCommunicationException {
        List<Value> evaluatedParameters = new ArrayList<>();
        for (TemplateExpression param: expr.getParameters()) {
            evaluatedParameters.add(param.accept(this));
        }

        expr.validate(evaluatedParameters);

        return expr.eval(context, evaluatedParameters);
    }


    @Override
    public Value visit(TernaryFunction expr) throws EnvironmentCommunicationException {
        List<TemplateExpression> parameters = expr.getParameters();
        if (parameters.isEmpty()) {
            throw new MalformedTemplateExpressionException("Function called without parameters");
        }
        if (parameters.size() == 1) {
            // No actual ternary, simply evaluate the parameter.
            return expr.getCondition().accept(this);
        }
        else if (parameters.size() == 3) {
            Value conditionResult = expr.getCondition().accept(this);
            if (conditionResult.isBoolean() && conditionResult.asBoolean().equals(Boolean.TRUE)) {
                return expr.getFirstOption().accept(this);
            }
            else if (conditionResult.isBoolean() && conditionResult.asBoolean().equals(Boolean.FALSE)) {
                return expr.getSecondOption().accept(this);
            }
        }

        throw new MalformedTemplateExpressionException(String.format("TernaryFunction called with wrong arguments: %s %s %s",
                expr.getCondition(), expr.getFirstOption(), expr.getSecondOption()));
    }


    @Override
    public Value visit(NamedArgumentFunction expr) throws EnvironmentCommunicationException {
        List<TemplateExpression> parameters = expr.getParameters();
        if (expr.validate(parameters)) {
            return new NamedArgumentValue(((StringValue) parameters.get(0)).value(), parameters.get(1).accept(this));
        }
        throw new MalformedTemplateExpressionException("NamedArgument malformed");
    }
}
