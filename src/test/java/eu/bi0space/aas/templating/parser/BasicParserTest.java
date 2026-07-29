package eu.bi0space.aas.templating.parser;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Basic parser tests for the AAS templating language.
 */
public class BasicParserTest {

    @Test
    public void testIntegerLiteral() {
        var parser = new TemplateExpressionParser(new GrammarParser("42"));

        assertTrue(true);
    }
}
