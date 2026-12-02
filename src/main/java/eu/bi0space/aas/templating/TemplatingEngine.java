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
package eu.bi0space.aas.templating;

import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.model.expression.TemplateExpression;
import eu.bi0space.aas.templating.model.expression.Value;
import eu.bi0space.aas.templating.parser.TemplateExpressionParser;
import eu.bi0space.aas.templating.visitor.TemplateExpressionEvaluator;
import java.util.Objects;


/**
 * The templating engine(tm).
 */
public class TemplatingEngine {

    private final EvaluationContext evaluationContext;

    public TemplatingEngine(EvaluationContext evaluationContext) {
        this.evaluationContext = Objects.requireNonNull(evaluationContext, "evaluationContext must not be null");
    }


    public Value evaluate(String templateExpression) throws MalformedTemplateExpressionException, EnvironmentCommunicationException {
        return new TemplateExpressionEvaluator(evaluationContext).evaluate(parse(templateExpression));
    }


    public static TemplateExpression parse(String templateExpression) throws MalformedTemplateExpressionException {
        return new TemplateExpressionParser(templateExpression).parseExpression();
    }
}
