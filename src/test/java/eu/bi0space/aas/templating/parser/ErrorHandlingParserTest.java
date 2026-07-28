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
            var parser = new AasTemplateParser("");
            parser.parse();
        });
    }

    @Test
    public void testInvalidSyntax() {
        assertThrows(Exception.class, () -> {
            var parser = new AasTemplateParser("1 +");
            parser.parse();
        });
    }

    @Test
    public void testUnclosedParen() {
        assertThrows(Exception.class, () -> {
            var parser = new AasTemplateParser("(1 + 2");
            parser.parse();
        });
    }

    @Test
    public void testUnclosedBrace() {
        assertThrows(Exception.class, () -> {
            var parser = new AasTemplateParser("${this:Value");
            parser.parse();
        });
    }
}