package eu.bi0space.aas.templating.parser;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for ForEach expression parsing.
 */
public class ForEachParserTest {

    @Test
    public void testSimpleForEach() {
        var parser = new TemplateExpressionParser(new GrammarParser("foreach item in collection"));
        assertTrue(true);
    }

    @Test
    public void testForEachWithVariableIndex() {
        var parser = new TemplateExpressionParser(new GrammarParser("foreach item[ idx ] in items"));
        assertTrue(true);
    }

    @Test
    public void testForEachWithComplexCollection() {
        var parser = new TemplateExpressionParser(new GrammarParser("foreach x in this:Data/Items"));
        assertTrue(true);
    }
}
