package eu.bi0space.aas.templating.parser;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for error handling in the parser.
 */
public class ErrorHandlingParserTest {

    @Test
    public void testEmptyInput() {
        assertThrows(Exception.class, () -> {
            var parser = new TemplateExpressionParser(new GrammarParser(""));
        });
    }

    @Test
    public void testInvalidSyntax() {
        assertThrows(Exception.class, () -> {
            var parser = new TemplateExpressionParser(new GrammarParser("1 +"));
        });
    }

    @Test
    public void testUnclosedParen() {
        assertThrows(Exception.class, () -> {
            var parser = new TemplateExpressionParser(new GrammarParser("(1 + 2"));
        });
    }

    @Test
    public void testUnclosedBrace() {
        assertThrows(Exception.class, () -> {
            var parser = new TemplateExpressionParser(new GrammarParser("${this:Value"));
        });
    }
}
