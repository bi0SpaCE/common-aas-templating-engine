package eu.bi0space.aas.templating.parser;

import eu.bi0space.aas.templating.parser.expression.TemplateExpression;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class ParserAndEvaluatorTest {

    // ---------- Helper  ----------
    private Object eval(String source) {
        var parser = new TemplateExpressionParser(new GrammarParser(source));
        TemplateExpression templateExpression = parser.parseExpression();
        var result = templateExpression.evaluate(new EvaluationContext());
        return result.value();
    }


    // ---------- 1. Constants ----------
    @Test
    public void testIntegerConstant() {
        assertEquals(42L, eval("42"));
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
        Map<Long, Double> expected = new HashMap<>();
        expected.put(0L, 42.0);
        expected.put(1L, 0.0);

        assertEquals(expected, eval("[(0, 42.0), (1, 0.0)]"));
    }


    // ---------- 3. Built-in DateTime ----------
    @Test
    public void testYearBuiltIn() {
        assertEquals(2026, eval("YEAR('2026-07-30T11:17:18')"));
    }


    // ---------- 4. Aggregate ----------
    @Test
    public void testMaxAggregate() {
        assertEquals(4L, eval("MAX(1, 2, 3, 4)"));
    }


    @Test
    public void testMinAggregate() {
        assertEquals(1L, eval("MIN(1, 2, 3, 4)"));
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


    // ---------- 5. Arithmetic ----------
    @Test
    public void testPrecedence() {
        assertEquals(14L, eval("2 + 3 * 4"));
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
        assertEquals(0L, eval("300 % 100"));
    }


    // ---------- 6. Comparison & logic ----------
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


    // ---------- 7. Ternary ----------
    @Test
    public void testTernaryHot() {
        assertEquals("Heiß", eval("120 > 100 ? 'Heiß' : 'Normal'"));
    }


    @Test
    public void testTernaryNormal() {
        assertEquals("Normal", eval("50 > 100 ? 'Heiß' : 'Normal'"));
    }


    // ---------- 8. Service-Call ----------
    @Test
    @Disabled("Service calls unimplemented")
    public void testServiceCall() {
        assertEquals("unknown::todo", eval("${service:weatherApi(city='Berlin'):temperature#value}"));
    }


    // ---------- 10. Capsulated ----------
    @Test
    public void testNestedConcatWithYear() {
        assertEquals("Bericht-2026-7",
                eval("CONCAT('Bericht-', YEAR('2026-07-30T11:17:18'), '-', 7)"));
    }


    @Test
    public void testNestedArithmetic() {
        assertEquals(5L, eval("(2 * 2 + 1) / 1"));
    }


    @Test
    public void testNestedArithmetic2() {
        assertEquals(1.5, eval("2 * 3 / 4 % 5"));
    }
}
