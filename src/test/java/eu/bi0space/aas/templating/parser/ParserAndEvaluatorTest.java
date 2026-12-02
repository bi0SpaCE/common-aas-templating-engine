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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import de.fraunhofer.iosb.ilt.faaast.service.Service;
import de.fraunhofer.iosb.ilt.faaast.service.assetconnection.AssetConnectionException;
import de.fraunhofer.iosb.ilt.faaast.service.exception.ConfigurationException;
import de.fraunhofer.iosb.ilt.faaast.service.exception.MessageBusException;
import de.fraunhofer.iosb.ilt.faaast.service.model.exception.PersistenceException;
import de.fraunhofer.iosb.ilt.faaast.service.starter.util.ServiceConfigHelper;
import eu.bi0space.aas.templating.context.EvaluationContextImpl;
import eu.bi0space.aas.templating.context.scope.DPPContext;
import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.helper.DPPHelper;
import eu.bi0space.aas.templating.model.expression.TemplateExpression;
import eu.bi0space.aas.templating.model.expression.TimeSeriesValue;
import eu.bi0space.aas.templating.model.expression.Value;
import eu.bi0space.aas.templating.model.expression.function.aggregate.TimeAverage;
import eu.bi0space.aas.templating.visitor.TemplateExpressionEvaluator;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.eclipse.digitaltwin.aas4j.v3.model.Submodel;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultSubmodel;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;


public class ParserAndEvaluatorTest {

    private Object eval(String source) throws EnvironmentCommunicationException {
        Value result;
        try {
            result = new TemplateExpressionEvaluator(new EvaluationContextImpl(new DPPContext(asSubmodel("bi0space-process"), asSubmodel("bi0space-batch"),
                    DPPHelper.asDPP("bi0space-dpp")),
                    new Service(ServiceConfigHelper.getDefaultServiceConfig()))).evaluate(parse(source));
        }
        catch (MessageBusException | ConfigurationException | PersistenceException | AssetConnectionException e) {
            throw new RuntimeException(e);
        }
        return result.value();
    }


    private TemplateExpression parse(String source) {
        var parser = new TemplateExpressionParser(source);
        return parser.parseExpression();

    }


    private Submodel asSubmodel(String id) {
        return new DefaultSubmodel.Builder()
                .id(id)
                .build();
    }


    @Test
    public void testIntegerConstant() throws EnvironmentCommunicationException {
        assertEquals(42L, eval("42"));
    }


    @Test
    public void testProcessReference() {
        // TODO eval with stub
        parse("${process:thus.one.idshort#value}");
    }


    @Test
    public void testNumberConstant() throws EnvironmentCommunicationException {
        assertEquals(3.14, eval("3.14"));
    }


    @Test
    public void testStringConstant() throws EnvironmentCommunicationException {
        assertEquals("Hello World", eval("'Hello World'"));
    }


    @Test
    public void testBooleanTrue() throws EnvironmentCommunicationException {
        assertEquals(true, eval("true"));
    }


    @Test
    public void testBooleanFalse() throws EnvironmentCommunicationException {
        assertEquals(false, eval("false"));
    }


    @Test
    public void testIdShortIndex() {
        // TODO evaluate with stub
        parse("${service:Sensor():[0]}");
    }


    @Test
    public void testOnlyField() {
        // TODO evaluate with stub
        parse("${service:Sensor():a#value}");
    }


    @Test
    public void testTimeSeries() throws EnvironmentCommunicationException {
        Map<Instant, Double> expected = Map.ofEntries(
                Map.entry(Instant.parse("2026-01-01T00:00:00Z"), 42.),
                Map.entry(Instant.parse("2026-01-31T00:00:00Z"), 0.0));

        assertEquals(expected, eval("[(2026-01-01T00:00:00Z, 42.0), (2026-01-31T00:00:00Z, 0.0)]"));
    }


    @Test
    public void testYearBuiltIn() throws EnvironmentCommunicationException {
        assertEquals(2026L, eval("YEAR('2026-07-30T11:17:18')"));
    }


    @Test
    public void testMaxAggregate() throws EnvironmentCommunicationException {
        assertEquals(4.0, eval("MAX(1, 2, 3.5, 4)"));
    }


    @Test
    public void testMaxAggregateTimeSeries() throws EnvironmentCommunicationException {
        assertEquals(42.0, eval("MAX([(2026-01-01T00:00:00Z, 42.0), (2026-01-31T00:00:00Z, 0.0)])"));
    }


    @Test
    public void testMinAggregate() throws EnvironmentCommunicationException {
        assertEquals(-5.0, eval("MIN(1.5, 2, 3, 4, -5)"));
    }


    @Test
    public void testConcat() throws EnvironmentCommunicationException {
        assertEquals("Serie-A", eval("CONCAT('Serie-', 'A')"));
    }


    @Test
    public void testTimeAverage() throws EnvironmentCommunicationException {
        assertEquals(2.375, eval("TIME_AVG([(2026-01-01T00:00:00Z, 0.0), (2026-01-02T00:00:00Z, 2.0), (2026-01-04T00:00:00Z, 4.0), (2026-01-05T00:00:00Z, 1.0)])"));
    }


    @Test
    public void testTimeAverageWithDateTimes() throws EnvironmentCommunicationException {
        double actual = (double) eval("TIME_AVG([(2026-01-01T00:00:00Z, 0.0), (2026-01-01T23:59:59Z, 1.0),(2026-01-02T00:00:00Z, 999.0), (2026-12-31T23:59:59Z, "
                + "999.0)])");
        double expected = 0.5 / 365 + (364 * 999.0) / 365;
        // Due to rounding errors and the step from 2026-01-01T23:59:59Z to 2026-01-02T00:00:00Z, we only look at two digits after the decimal point
        assertEquals(Math.round(expected * 100), Math.round(actual * 100));
    }


    @Test
    public void testPrecedence() throws EnvironmentCommunicationException {
        assertEquals(14L, eval("2 + 3 * 4"));
    }


    @Test
    public void testParenthesizedArithmetic() throws EnvironmentCommunicationException {
        assertEquals(2.5, eval("(10 - 5) / 2"));
    }


    @Test
    public void testUnaryMinus() throws EnvironmentCommunicationException {
        assertEquals(-5L, eval("-5"));
    }


    @Test
    public void testModulo() throws EnvironmentCommunicationException {
        assertEquals(0L, eval("300 % 100"));
    }


    @Test
    public void testGreaterThan() throws EnvironmentCommunicationException {
        assertEquals(false, eval("80 > 80"));
    }


    @Test
    public void testLessOrEqual() throws EnvironmentCommunicationException {
        assertEquals(true, eval("100 <= 100"));
    }


    @Test
    public void testStringEquality() throws EnvironmentCommunicationException {
        assertEquals(true, eval("'OK' = 'OK'"));
    }


    @Test
    public void testLogicalAnd() throws EnvironmentCommunicationException {
        assertEquals(true, eval("25 > 20 & 25 < 30"));
    }


    @Test
    public void testLogicalOr() throws EnvironmentCommunicationException {
        assertEquals(true, eval("false | true"));
    }


    @Test
    public void testLogicalNot() throws EnvironmentCommunicationException {
        assertEquals(false, eval("!true"));
    }


    @Test
    public void testTernaryHot() throws EnvironmentCommunicationException {
        assertEquals("Heiß", eval("120 > 100 ? 'Heiß' : 'Normal'"));
    }


    @Test
    public void testTernaryNormal() throws EnvironmentCommunicationException {
        assertEquals("Normal", eval("50 > 100 ? 'Heiß' : 'Normal'"));
    }


    @Test
    @Disabled("Service calls unimplemented")
    public void testServiceCall() throws EnvironmentCommunicationException {
        assertEquals("unknown::todo", eval("${service:weatherApi(city='Berlin'):temperature#value}"));
    }


    @Test
    public void testNestedConcatWithYear() throws EnvironmentCommunicationException {
        assertEquals("Bericht-2026-7",
                eval("CONCAT('Bericht-', YEAR('2026-07-30T11:17:18'), '-', 7)"));
    }


    @Test
    public void testNestedArithmetic() throws EnvironmentCommunicationException {
        assertEquals(5., eval("(2 * 2 + 1) / 1"));
    }


    @Test
    public void testNestedArithmetic2() throws EnvironmentCommunicationException {
        assertEquals(1.5, eval("2 * 3 / 4 % 5"));
    }


    @Test
    public void testMaxOfDateTimes() throws EnvironmentCommunicationException {
        assertEquals(Instant.parse("2026-03-01T00:00:00Z"), eval("MAX(2026-01-01T00:00:00Z, 2026-03-01T00:00:00Z)"));
    }


    @Test
    public void testMinOfDateTimes() throws EnvironmentCommunicationException {
        assertEquals(Instant.parse("2026-01-01T00:00:00Z"), eval("MIN(2026-03-01T00:00:00Z, 2026-01-01T00:00:00Z)"));
    }


    @Test
    public void testMinAggregateTimeSeries() throws EnvironmentCommunicationException {
        assertEquals(0.0, eval("MIN([(2026-01-01T00:00:00Z, 42.0), (2026-01-31T00:00:00Z, 0.0)])"));
    }


    @Test
    public void testAvgAggregateTimeSeries() throws EnvironmentCommunicationException {
        assertEquals(21.0, eval("AVG([(2026-01-01T00:00:00Z, 42.0), (2026-01-31T00:00:00Z, 0.0)])"));
    }


    @Test
    public void testAvgOfIntegersIsNotTruncated() throws EnvironmentCommunicationException {
        assertEquals(1.5, eval("AVG(1, 2)"));
    }


    @Test
    public void testMaxOfIntegersStaysIntegral() throws EnvironmentCommunicationException {
        assertEquals(2L, eval("MAX(1, 2)"));
    }


    @Test
    public void testConcatFormatting() throws EnvironmentCommunicationException {
        assertEquals("v10000000.0|0.00001|2.0|true", eval("CONCAT('v', 10000000.0, '|', 0.00001, '|', 2.0, '|', TRUE)"));
    }


    @Test
    public void testConcatRejectsMixedSeries() {
        assertThrows(MalformedTemplateExpressionException.class, () -> eval("CONCAT([(2026-01-01T00:00:00Z, 1)], 'a')"));
    }


    @Test
    public void testBooleanLiteralsIgnoreCase() throws EnvironmentCommunicationException {
        assertEquals(true, eval("TRUE & !False"));
    }


    @Test
    public void testConcatOfNumbers() throws EnvironmentCommunicationException {
        assertEquals("12", eval("CONCAT(1, 2)"));
    }


    @Test
    public void testYearOfDateTime() throws EnvironmentCommunicationException {
        assertEquals(2026L, eval("YEAR(2026-07-30T11:17:18Z)"));
    }


    @Test
    public void testYearOfInvalidString() {
        assertThrows(MalformedTemplateExpressionException.class, () -> eval("YEAR('not a date')"));
    }


    @Test
    public void testMaxOfMixedArguments() {
        assertThrows(MalformedTemplateExpressionException.class, () -> eval("MAX('a', 1)"));
    }


    @Test
    public void testIntegerArithmeticStaysIntegral() throws EnvironmentCommunicationException {
        assertEquals(2L, eval("1 + 1"));
        assertEquals(-3L, eval("-3"));
    }


    @Test
    public void testDecimalArithmetic() throws EnvironmentCommunicationException {
        assertEquals(2.5, eval("1 + 1.5"));
        assertEquals(-2.0, eval("-2.0"));
        assertEquals(0.5, eval("1 / 2"));
    }


    @Test
    public void testIntegerOverflowFallsBackToDecimal() throws EnvironmentCommunicationException {
        assertEquals(9223372036854775807.0 + 1, eval("9223372036854775807 + 1"));
    }


    @Test
    public void testModuloByZero() throws EnvironmentCommunicationException {
        assertEquals(Double.NaN, eval("1 % 0"));
    }


    @Test
    public void testNumbersEqualByValue() throws EnvironmentCommunicationException {
        assertEquals(true, eval("1 = 1.0"));
        assertEquals(true, eval("YEAR('2026-07-30T11:17:18') = 2026"));
        assertEquals(false, eval("1 = 2"));
    }


    @Test
    public void testMaxOfDecimalsStaysDecimal() throws EnvironmentCommunicationException {
        assertEquals(2.0, eval("MAX(1.0, 2.0)"));
    }


    @Test
    public void testTimeAverageOfSingleSample() throws EnvironmentCommunicationException {
        assertEquals(42.0, eval("TIME_AVG([(2026-01-01T00:00:00Z, 42.0)])"));
    }


    @Test
    public void testTrailingInputIsRejected() {
        for (String source: List.of("1 2", "1 + 2 )", "1.5.2", "1 < 2 < 3")) {
            assertThrows(MalformedTemplateExpressionException.class, () -> eval(source), source);
        }
    }


    @Test
    public void testMinusWithoutSpaces() throws EnvironmentCommunicationException {
        assertEquals(3.5, eval("5-1.5"));
        assertEquals(4L, eval("5-1"));
    }


    @Test
    public void testTimeSeriesNegativeSample() throws EnvironmentCommunicationException {
        assertEquals(Map.of(Instant.parse("2026-01-01T00:00:00Z"), -5.0), eval("[(2026-01-01T00:00:00Z, -5)]"));
    }


    @Test
    public void testTimeSeriesDuplicateTimestamp() {
        assertThrows(MalformedTemplateExpressionException.class, () -> eval("[(2026-01-01T00:00:00Z, 1), (2026-01-01T00:00:00Z, 2)]"));
    }


    @Test
    public void testEscapedQuote() throws EnvironmentCommunicationException {
        assertEquals("it's", eval("'it''s'"));
    }


    @Test
    public void testHoursOfUtcString() throws EnvironmentCommunicationException {
        assertEquals(10L, eval("HOURS('2020-01-01T10:00:00Z')"));
    }


    @Test
    public void testMaxOfLargeIntegers() throws EnvironmentCommunicationException {
        assertEquals(9007199254740993L, eval("MAX(9007199254740993, 1)"));
    }


    @Test
    public void testSignedZeroAndNaN() throws EnvironmentCommunicationException {
        assertEquals(true, eval("0.0 = -0.0"));
        assertEquals(false, eval("0.0 / 0.0 = 0.0 / 0.0"));
        assertEquals(false, eval("0.0 / 0.0 < 1"));
    }


    @Test
    public void testInvalidLiterals() {
        assertThrows(MalformedTemplateExpressionException.class, () -> eval("123456789012345678901"));
        assertThrows(MalformedTemplateExpressionException.class, () -> eval("YEAR(2020-02-31T00:00:00Z)"));
    }


    @Test
    public void testLogicalShortCircuit() throws EnvironmentCommunicationException {
        assertEquals(false, eval("false & 5"));
        assertEquals(true, eval("true | 5"));
        assertThrows(MalformedTemplateExpressionException.class, () -> eval("true & 5"));
    }


    @Test
    public void testArrayIndexAfterIdShort() {
        parse("${this:a[0]}");
        parse("${this:a.b[0].c}");
    }


    @Test
    public void testDateTimeStringWithTimezoneOffset() throws EnvironmentCommunicationException {
        assertEquals(10L, eval("HOURS('2020-01-01T12:00:00+02:00')"));
    }


    @Test
    public void testLargeIntegerComparedToDouble() throws EnvironmentCommunicationException {
        assertEquals(false, eval("9007199254740993 = 9007199254740992.0"));
        assertEquals(true, eval("9007199254740993 > 9007199254740992.0"));
    }


    @Test
    public void testTimeAverageSubMillisecond() {
        TimeSeriesValue series = new TimeSeriesValue(Map.of(
                Instant.parse("2026-01-01T00:00:00.000000100Z"), 1.0,
                Instant.parse("2026-01-01T00:00:00.000000300Z"), 3.0));
        assertEquals(2.0, new TimeAverage(List.of(series)).apply(List.of(series)).value());
    }


    @Test
    public void testNullExpressionRejected() {
        assertThrows(MalformedTemplateExpressionException.class, () -> new TemplateExpressionParser(null));
    }


    @Test
    public void testArrayIndexOverflowRejected() {
        assertThrows(MalformedTemplateExpressionException.class, () -> parse("${this:a[999999999999]}"));
    }
}
