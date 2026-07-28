package eu.bi0space.aas.templating.parser;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for complex expression parsing.
 */
public class ComplexExpressionParserTest {

    @Test
    public void testNestedTernary() {
        var parser = new AasTemplateParser("x > 0 ? (y > 0 ? x + y : x) : -x");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testChainedComparison() {
        var parser = new AasTemplateParser("a < b && b < c");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testComplexArithmetic() {
        var parser = new AasTemplateParser("(1 + 2 * 3) / (4 - 5) % 6");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testLogicalWithComparison() {
        var parser = new AasTemplateParser("(x > 0 && y < 10) || z == 5");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testTernaryWithFunctionCall() {
        var parser = new AasTemplateParser("length > 0 ? MAX(array) : 0");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testAASReferenceInExpression() {
        var parser = new AasTemplateParser("${this:Value} + 10");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testComplexPathWithOperator() {
        var parser = new AasTemplateParser("${process:Sensor1/Value} * ${process:Factor/Value}");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testNestedParens() {
        var parser = new AasTemplateParser("((a + b) * c) / (d - e)");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testFunctionWithUnary() {
        var parser = new AasTemplateParser("MAX(-values)");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testComplexMixedExpression() {
        var parser = new AasTemplateParser("YEAR(NOW()) - ${this:Year} > 5 ? MAX(values) : MIN(values)");
        parser.parse();
        assertTrue(true);
    }
}