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
import eu.bi0space.aas.templating.model.expression.function.Function;
import eu.bi0space.aas.templating.model.expression.function.aggregate.Avg;
import eu.bi0space.aas.templating.model.expression.function.aggregate.Concat;
import eu.bi0space.aas.templating.model.expression.function.aggregate.Integral;
import eu.bi0space.aas.templating.model.expression.function.aggregate.Max;
import eu.bi0space.aas.templating.model.expression.function.aggregate.Min;
import eu.bi0space.aas.templating.model.expression.function.datetime.Day;
import eu.bi0space.aas.templating.model.expression.function.datetime.Hours;
import eu.bi0space.aas.templating.model.expression.function.datetime.Minutes;
import eu.bi0space.aas.templating.model.expression.function.datetime.Month;
import eu.bi0space.aas.templating.model.expression.function.datetime.Seconds;
import eu.bi0space.aas.templating.model.expression.function.datetime.Year;
import eu.bi0space.aas.templating.model.expression.function.nullary.Id;
import eu.bi0space.aas.templating.model.expression.function.nullary.Now;
import eu.bi0space.aas.templating.parser.Node;
import eu.bi0space.aas.templating.parser.ast.BIF_AVG;
import eu.bi0space.aas.templating.parser.ast.BIF_CONCAT;
import eu.bi0space.aas.templating.parser.ast.BIF_DAY;
import eu.bi0space.aas.templating.parser.ast.BIF_HOURS;
import eu.bi0space.aas.templating.parser.ast.BIF_ID;
import eu.bi0space.aas.templating.parser.ast.BIF_INTEGRAL;
import eu.bi0space.aas.templating.parser.ast.BIF_MAX;
import eu.bi0space.aas.templating.parser.ast.BIF_MIN;
import eu.bi0space.aas.templating.parser.ast.BIF_MINUTES;
import eu.bi0space.aas.templating.parser.ast.BIF_MONTH;
import eu.bi0space.aas.templating.parser.ast.BIF_NOW;
import eu.bi0space.aas.templating.parser.ast.BIF_SECONDS;
import eu.bi0space.aas.templating.parser.ast.BIF_YEAR;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;


/**
 * Creates built-in functions such as {@code YEAR(...)}, {@code NOW()} or {@code MAX(...)}.
 */
public class BuiltInFunctionFactory {

    private static final Map<Class<? extends Node>, java.util.function.Function<TemplateExpression, Function>> UNARY = Map.ofEntries(
            Map.entry(BIF_YEAR.class, Year::new),
            Map.entry(BIF_MONTH.class, Month::new),
            Map.entry(BIF_DAY.class, Day::new),
            Map.entry(BIF_HOURS.class, Hours::new),
            Map.entry(BIF_MINUTES.class, Minutes::new),
            Map.entry(BIF_SECONDS.class, Seconds::new));

    private static final Map<Class<? extends Node>, Supplier<Function>> NULLARY = Map.ofEntries(
            Map.entry(BIF_NOW.class, Now::new),
            Map.entry(BIF_ID.class, Id::new));

    private static final Map<Class<? extends Node>, java.util.function.Function<List<TemplateExpression>, Function>> VARIADIC = Map.ofEntries(
            Map.entry(BIF_MIN.class, Min::new),
            Map.entry(BIF_MAX.class, Max::new),
            Map.entry(BIF_AVG.class, Avg::new),
            Map.entry(BIF_INTEGRAL.class, Integral::new),
            Map.entry(BIF_CONCAT.class, Concat::new));

    private BuiltInFunctionFactory() {}


    public static Function unary(Node function, TemplateExpression operand) {
        return lookup(UNARY, function).apply(operand);
    }


    public static Function nullary(Node function) {
        return lookup(NULLARY, function).get();
    }


    public static Function variadic(Node function, List<TemplateExpression> arguments) {
        return lookup(VARIADIC, function).apply(arguments);
    }


    private static <T> T lookup(Map<Class<? extends Node>, T> factories, Node function) {
        T factory = factories.get(function.getClass());
        if (factory == null) {
            throw new MalformedTemplateExpressionException(
                    "Built-in function %s not supported".formatted(function));
        }
        return factory;
    }
}
