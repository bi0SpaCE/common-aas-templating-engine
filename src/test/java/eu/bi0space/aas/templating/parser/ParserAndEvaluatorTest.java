package eu.bi0space.aas.templating.parser;

import eu.bi0space.aas.templating.parser.expression.TemplateExpression;
import eu.bi0space.aas.templating.parser.expression.value.NumberValue;
import org.eclipse.digitaltwin.aas4j.v3.model.Environment;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultEnvironment;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.AbstractMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class ParserAndEvaluatorTest {

    // ---------- Helper  ----------
    private Object eval(String source) {
        return eval(source, new DefaultEnvironment());
    }


    private Object eval(String source, Environment environment) {
        var parser = new TemplateExpressionParser(source);
        TemplateExpression templateExpression = parser.parseExpression();

        var result = templateExpression.evaluate(new EvaluationContext(environment));
        return result.value();
    }


    @Test
    public void testIntegerConstant() {
        assertEquals(42L, eval("42"));
    }




    @Test
    public void testProcessReference() {
        // TODO casting of return values from AAS environment/function calls
        assertEquals("STRING::42", eval("${process:thijs.one.idshort#value}"));
    }


    @Test
    public void testNumberConstant() {
        assertEquals(3.14, eval("3.14"));
    }


    @Test
    public void testStringConstant() {
        assertEquals("Hello World", eval("'Hello World'"));
    }


    @Test
    public void testBooleanTrue() {
        assertEquals(true, eval("true"));
    }


    @Test
    public void testBooleanFalse() {
        assertEquals(false, eval("false"));
    }


    @Test
    public void testTimeSeries() {
        List<Map.Entry<NumberValue, NumberValue>> expected = List.of(
                new AbstractMap.SimpleEntry<>(new NumberValue(0L), new NumberValue(42.)),
                new AbstractMap.SimpleEntry<>(new NumberValue(1L), new NumberValue(0.0)));

        assertEquals(expected, eval("[(0, 42.0), (1, 0.0)]"));
    }


    @Test
    public void testYearBuiltIn() {
        assertEquals(2026, eval("YEAR('2026-07-30T11:17:18')"));
    }


    @Test
    public void testMaxAggregate() {
        assertEquals(4.0, eval("MAX(1, 2, 3.5, 4)"));
    }


    @Test
    public void testMinAggregate() {
        assertEquals(1.5, eval("MIN(1.5, 2, 3, 4)"));
    }


    @Test
    public void testConcat() {
        assertEquals("Serie-A", eval("CONCAT('Serie-', 'A')"));
    }


    @Test
    public void testIntegral() {
        assertEquals(9.5, eval("INTEGRAL([(0, 0.0), (1, 2.0), (3, 4.0), (4, 1.0)])"));
    }


    @Test
    public void testIntegralWithDateTimes() {
        double actual = (double) eval("INTEGRAL([(2026-01-01T00:00:00Z, 0.0), (2026-01-01T23:59:59Z, 1.0),(2026-01-02T00:00:00Z, 999.0), (2026-12-31T23:59:59Z, "
                + "999.0)])");
        double expected = 0.5 / 365 + (364 * 999.0) / 365;
        // Due to rounding errors and the step from 2026-01-01T23:59:59Z to 2026-01-02T00:00:00Z, we only look at two digits after the decimal point
        assertEquals(Math.round(expected * 100), Math.round(actual * 100));
    }


    @Test
    public void testIntegralWithNegativeValues() {
        assertEquals(4.5, eval("INTEGRAL([(0, -2.0), (1, 0.0), (2, 3.0), (4, 1.0)])"));
    }


    @Test
    public void testIntegralSinglePoint() {
        assertEquals(0.0, eval("INTEGRAL([(5, 42.0)])"));
    }


    @Test
    public void testIntegralHalfWidthSegment() {
        assertEquals(9.5, eval("INTEGRAL([(0, 1.0), (2, 3.0), (2.5, 9.0), (3, 1.0)])"));
    }


    @Test
    public void testPrecedence() {
        assertEquals(14.0, eval("2 + 3 * 4"));
    }


    @Test
    public void testParenthesizedArithmetic() {
        assertEquals(2.5, eval("(10 - 5) / 2"));
    }


    @Test
    public void testUnaryMinus() {
        assertEquals(-5L, eval("-5"));
    }


    @Test
    public void testModulo() {
        assertEquals(0., eval("300 % 100"));
    }


    @Test
    public void testGreaterThan() {
        assertEquals(false, eval("80 > 80"));
    }


    @Test
    public void testLessOrEqual() {
        assertEquals(true, eval("100 <= 100"));
    }


    @Test
    public void testStringEquality() {
        assertEquals(true, eval("'OK' = 'OK'"));
    }


    @Test
    public void testLogicalAnd() {
        assertEquals(true, eval("25 > 20 & 25 < 30"));
    }


    @Test
    public void testLogicalOr() {
        assertEquals(true, eval("false | true"));
    }


    @Test
    public void testLogicalNot() {
        assertEquals(false, eval("!true"));
    }


    @Test
    public void testTernaryHot() {
        assertEquals("Heiß", eval("120 > 100 ? 'Heiß' : 'Normal'"));
    }


    @Test
    public void testTernaryNormal() {
        assertEquals("Normal", eval("50 > 100 ? 'Heiß' : 'Normal'"));
    }


    @Test
    @Disabled("Service calls unimplemented")
    public void testServiceCall() {
        assertEquals("unknown::todo", eval("${service:weatherApi(city='Berlin'):temperature#value}"));
    }


    @Test
    public void testNestedConcatWithYear() {
        assertEquals("Bericht-2026-7",
                eval("CONCAT('Bericht-', YEAR('2026-07-30T11:17:18'), '-', 7)"));
    }


    @Test
    public void testNestedArithmetic() {
        assertEquals(5., eval("(2 * 2 + 1) / 1"));
    }


    @Test
    public void testNestedArithmetic2() {
        assertEquals(1.5, eval("2 * 3 / 4 % 5"));
    }
}
