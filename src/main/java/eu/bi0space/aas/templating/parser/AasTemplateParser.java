package eu.bi0space.aas.templating.parser;

import eu.bi0space.aas.templating.parser.ast.Expression;

/**
 * Wrapper class for the CongoCC-generated parser.
 * Provides a convenient parse() method for testing.
 */
public class AasTemplateParser {

    private final GrammarParser parser;

    /**
     * Create a parser with the given input string.
     */
    public AasTemplateParser(String input) {
        this.parser = new GrammarParser(input);
    }

    /**
     * Parse the expression and return the result.
     */
    public Expression parse() {
        parser.Expression();
        return null; // TODO: implement proper return value
    }
}