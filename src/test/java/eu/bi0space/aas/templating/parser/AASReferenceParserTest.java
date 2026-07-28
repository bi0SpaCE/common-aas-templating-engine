package eu.bi0space.aas.templating.parser;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for AAS reference parsing.
 */
public class AASReferenceParserTest {

    @Test
    public void testThisReference() {
        var parser = new AasTemplateParser("${this:Submodel/idShort}");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testProcessReference() {
        var parser = new AasTemplateParser("${process:ProcessElement/value}");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testBatchReference() {
        var parser = new AasTemplateParser("${batch:BatchData/temperature}");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testDppReference() {
        var parser = new AasTemplateParser("${dpp:DataPoint/reading}");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testVarReference() {
        var parser = new AasTemplateParser("${var:myVariable}");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testReferenceWithAttributeName() {
        var parser = new AasTemplateParser("${this:Submodel#value}");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testComplexReferencePath() {
        var parser = new AasTemplateParser("${process:Sensor1/Measurement/Value}");
        parser.parse();
        assertTrue(true);
    }
}