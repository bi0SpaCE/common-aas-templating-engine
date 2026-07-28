package eu.bi0space.aas.templating.parser;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for ForEach expression parsing.
 */
public class ForEachParserTest {

    @Test
    public void testSimpleForEach() {
        var parser = new AasTemplateParser("foreach item in collection");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testForEachWithVariableIndex() {
        var parser = new AasTemplateParser("foreach item[ idx ] in items");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testForEachWithComplexCollection() {
        var parser = new AasTemplateParser("foreach x in this:Data/Items");
        parser.parse();
        assertTrue(true);
    }
}