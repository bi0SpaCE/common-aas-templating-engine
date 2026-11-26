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

import static org.junit.jupiter.api.Assertions.assertEquals;

import eu.bi0space.aas.templating.TemplatingEngine;
import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.model.expression.TemplateExpression;
import eu.bi0space.aas.templating.model.expression.value.NumberValue;
import eu.bi0space.aas.templating.model.expression.value.internal.aas.NamedArgumentValue;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;


public class TemplateExpressionWalkerTest {

    private static final class NameCollector extends TemplateExpressionWalker<Void> {

        private final List<String> names = new ArrayList<>();

        @Override
        public Void visit(TemplateExpression expr) {
            names.add(expr.getClass().getSimpleName());
            return null;
        }
    }

    private static final class NodeCounter extends TemplateExpressionWalker<Integer> {

        @Override
        protected Integer combineResults(Integer parentResult, Integer childResult) {
            return parentResult + childResult;
        }


        @Override
        public Integer visit(TemplateExpression expr) {
            return 1;
        }
    }

    private List<String> walk(String source) throws MalformedTemplateExpressionException, EnvironmentCommunicationException {
        NameCollector collector = new NameCollector();
        collector.walk(TemplatingEngine.parse(source));
        return collector.names;
    }


    @Test
    public void testWalkSingleValue() throws MalformedTemplateExpressionException, EnvironmentCommunicationException {
        assertEquals(List.of("NumberValue"), walk("42"));
    }


    @Test
    public void testWalkArithmeticPreOrder() throws MalformedTemplateExpressionException, EnvironmentCommunicationException {
        assertEquals(List.of("Add", "NumberValue", "NumberValue"), walk("1 + 2"));
    }


    @Test
    public void testWalkRespectsPrecedence() throws MalformedTemplateExpressionException, EnvironmentCommunicationException {
        assertEquals(List.of("Add", "NumberValue", "Multiply", "NumberValue", "NumberValue"), walk("2 + 3 * 4"));
    }


    @Test
    public void testWalkTernary() throws MalformedTemplateExpressionException, EnvironmentCommunicationException {
        assertEquals(List.of("TernaryFunction", "GreaterThan", "NumberValue", "NumberValue", "StringValue", "StringValue"),
                walk("120 > 100 ? 'Heiß' : 'Normal'"));
    }


    @Test
    public void testWalkTimeSeries() throws MalformedTemplateExpressionException, EnvironmentCommunicationException {
        assertEquals(List.of("TimeSeriesCombiner", "DateTimeValue", "NumberValue", "DateTimeValue", "NumberValue"),
                walk("[(2026-01-01T00:00:00Z, 1.0), (2026-01-31T00:00:00Z, 2.0)]"));
    }


    @Test
    public void testWalkBuiltIn() throws MalformedTemplateExpressionException, EnvironmentCommunicationException {
        assertEquals(List.of("Concat", "StringValue", "Year", "StringValue"), walk("CONCAT('Bericht-', YEAR('2026-07-30T11:17:18'))"));
    }


    @Test
    public void testWalkUnaryAndLogical() throws MalformedTemplateExpressionException, EnvironmentCommunicationException {
        assertEquals(List.of("And", "NegateBoolean", "BooleanValue", "Or", "BooleanValue", "BooleanValue"), walk("!false & (false | true)"));
    }


    @Test
    public void testWalkNamedArgumentValueConstant() throws MalformedTemplateExpressionException, EnvironmentCommunicationException {
        NameCollector collector = new NameCollector();
        collector.walk(new NamedArgumentValue("key", new NumberValue(42)));
        assertEquals(List.of("NamedArgumentValue", "NumberValue"), collector.names);
    }


    @Test
    public void testCountNodes() throws MalformedTemplateExpressionException, EnvironmentCommunicationException {
        TemplateExpression expr = TemplatingEngine.parse("(2 * 2 + 1) / 1");
        assertEquals(7, new NodeCounter().walk(expr));
    }


    @Test
    public void testAcceptStartsWalk() throws MalformedTemplateExpressionException, EnvironmentCommunicationException {
        NameCollector collector = new NameCollector();
        TemplatingEngine.parse("true").accept(collector);
        assertEquals(List.of("BooleanValue"), collector.names);
    }
}
