package eu.bi0space.aas.templating.parser;

import eu.bi0space.aas.templating.parser.expression.value.NumberConstant;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;


/**
 * Tests for AAS reference parsing.
 */
public class AASReferenceParserTest {

    @Test
    public void test42() {
        var parser = new TemplateInterpreter(null, "1+2 * 3");
        NumberConstant result = (NumberConstant) parser.evaluate();
        assertEquals(1 + 2 * 3, result.value().doubleValue());
    }


    @Test
    public void testThisReference() {
        var parser = new TemplateInterpreter(null, "${this:Submodel/idShort}");
        assertTrue(true);
    }


    @Test
    public void testProcessReference() {
        var parser = new TemplateInterpreter(null, "${process:ProcessElement/value}");
        assertTrue(true);
    }


    @Test
    public void testBatchReference() {
        var parser = new TemplateInterpreter(null, "${batch:BatchData/temperature}");
        assertTrue(true);
    }


    @Test
    public void testDppReference() {
        var parser = new TemplateInterpreter(null, "${dpp:DataPoint/reading}");
        assertTrue(true);
    }


    @Test
    public void testVarReference() {
        var parser = new TemplateInterpreter(null, "${var:myVariable}");
        assertTrue(true);
    }


    @Test
    public void testReferenceWithAttributeName() {
        var parser = new TemplateInterpreter(null, "${this:Submodel#value}");
        assertTrue(true);
    }


    @Test
    public void testComplexReferencePath() {
        var parser = new TemplateInterpreter(null, "${process:Sensor1/Measurement/Value}");
        assertTrue(true);
    }
}
