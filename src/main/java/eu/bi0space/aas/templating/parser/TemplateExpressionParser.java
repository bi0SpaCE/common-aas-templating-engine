package eu.bi0space.aas.templating.parser;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class TemplateExpressionParser extends Node.Visitor {

    private static final Logger LOGGER = LoggerFactory.getLogger(TemplateExpressionParser.class.getName());
    private final GrammarParser grammarParser;


    public TemplateExpressionParser(GrammarParser grammarParser) {
        this.grammarParser = grammarParser;
    }

}
