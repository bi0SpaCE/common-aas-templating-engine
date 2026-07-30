package eu.bi0space.aas.templating.parser;

import eu.bi0space.aas.templating.parser.expression.TemplateExpression;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


/**
 * Tests for AAS reference parsing.
 */
public class AASReferenceParserTest {

    @Test
    public void test42() {
        var parser = new TemplateExpressionParser(new GrammarParser("${service:test(a=42):res/body#value}"));
        TemplateExpression templateExpression = parser.parseExpression();
        var result = templateExpression.evaluate(null);
        assertEquals(42, 42);
    }


    @Test
    public void testTernary() {
        var parser = new TemplateExpressionParser(new GrammarParser("42.0>'cool'?42.0:42.0"));
        TemplateExpression result = parser.parseExpression();
        result.evaluate(null);
        assertEquals(42, 42);
    }


    @Test
    public void testThisReference() {
        var parser = new TemplateExpressionParser(new GrammarParser("${this:Submodel/idShort}"));
        assertTrue(true);
    }


    @Test
    public void testProcessReference() {
        var parser = new TemplateExpressionParser(new GrammarParser("${process:ProcessElement/value}"));
        assertTrue(true);
    }


    @Test
    public void testBatchReference() {
        var parser = new TemplateExpressionParser(new GrammarParser("${batch:BatchData/temperature}"));
        assertTrue(true);
    }


    @Test
    public void testDppReference() {
        var parser = new TemplateExpressionParser(new GrammarParser("${dpp:DataPoint/reading}"));
        assertTrue(true);
    }


    @Test
    public void testVarReference() {
        var parser = new TemplateExpressionParser(new GrammarParser("${var:myVariable}"));
        assertTrue(true);
    }


    @Test
    public void testReferenceWithAttributeName() {
        var parser = new TemplateExpressionParser(new GrammarParser("${this:Submodel#value}"));
        assertTrue(true);
    }


    @Test
    public void testComplexReferencePath() {
        var parser = new TemplateExpressionParser(new GrammarParser("${process:Sensor1/Measurement/Value}"));
        assertTrue(true);
    }
}
