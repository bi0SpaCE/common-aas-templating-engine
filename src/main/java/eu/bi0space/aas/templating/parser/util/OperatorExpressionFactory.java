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
package eu.bi0space.aas.templating.parser.util;

import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.model.expression.TemplateExpression;
import eu.bi0space.aas.templating.model.expression.function.arithmetic.Add;
import eu.bi0space.aas.templating.model.expression.function.arithmetic.Divide;
import eu.bi0space.aas.templating.model.expression.function.arithmetic.Modulo;
import eu.bi0space.aas.templating.model.expression.function.arithmetic.Multiply;
import eu.bi0space.aas.templating.model.expression.function.arithmetic.Subtract;
import eu.bi0space.aas.templating.model.expression.function.comparison.Equal;
import eu.bi0space.aas.templating.model.expression.function.comparison.GreaterThan;
import eu.bi0space.aas.templating.model.expression.function.comparison.GreaterThanEqual;
import eu.bi0space.aas.templating.model.expression.function.comparison.LessThan;
import eu.bi0space.aas.templating.model.expression.function.comparison.LessThanEqual;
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
import eu.bi0space.aas.templating.parser.combiner.IdShortPathCombiner;
import java.util.Map;
import java.util.function.Supplier;


/**
 * Note: This factory returns valid template expressions only for (>1)-ary functions.
 */
public class OperatorExpressionFactory {

    private static final Map<Class<? extends Node>, Supplier<TemplateExpression>> FACTORIES = Map.ofEntries(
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

    private OperatorExpressionFactory() {}


    public static TemplateExpression getFor(Node operator) {
        Supplier<TemplateExpression> factory = FACTORIES.get(operator.getClass());
        if (factory == null) {
            throw new MalformedTemplateExpressionException(
                    "Operator %s not supported".formatted(operator));
        }
        return factory.get();
    }
}
