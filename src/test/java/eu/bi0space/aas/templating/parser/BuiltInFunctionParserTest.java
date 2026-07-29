package eu.bi0space.aas.templating.parser;

import eu.bi0space.aas.templating.parser.ast.AggregateBuiltIn;
import eu.bi0space.aas.templating.parser.ast.ArgumentList;
import eu.bi0space.aas.templating.parser.ast.DateTimeBuiltIn;
import eu.bi0space.aas.templating.parser.ast.NullaryBuiltIn;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;


/**
 * Tests for built-in function parsing.
 */
public class BuiltInFunctionParserTest {

    private final String LPAREN = "(";
    private final String RPAREN = ")";
    private final String COMMA = ",";
    private final String testString = "'my-string-constant'";


    @Test
    public void testYearFunction() {
        assertDateTimeTemplate("YEAR", LPAREN, testString, RPAREN);

    }


    @Test
    public void testMonthFunction() {
        assertDateTimeTemplate("MONTH", LPAREN, testString, RPAREN);
    }


    @Test
    public void testDayFunction() {
        assertDateTimeTemplate("DAY", LPAREN, testString, RPAREN);
    }


    @Test
    public void testHoursFunction() {
        assertDateTimeTemplate("HOURS", LPAREN, testString, RPAREN);
    }


    @Test
    public void testMinutesFunction() {
        assertDateTimeTemplate("MINUTES", LPAREN, testString, RPAREN);
    }


    @Test
    public void testSecondsFunction() {
        assertDateTimeTemplate("SECONDS", LPAREN, testString, RPAREN);
    }


    @Test
    public void testNowFunction() {
        assertNullaryTemplate("NOW", LPAREN, RPAREN);
    }


    @Test
    public void testIdFunction() {
        assertNullaryTemplate("ID", LPAREN, RPAREN);
    }


    @Test
    public void testMinFunction() {
        assertAggregateBuiltIn("MIN", LPAREN, testString, COMMA, testString, COMMA, testString, RPAREN);
    }


    @Test
    public void testMaxFunction() {
        assertAggregateBuiltIn("MAX", LPAREN, testString, COMMA, testString, COMMA, testString, RPAREN);
    }


    @Test
    public void testAvgFunction() {
        assertAggregateBuiltIn("AVG", LPAREN, testString, COMMA, testString, COMMA, testString, RPAREN);
    }


    @Test
    public void testIntervalFunction() {
        assertAggregateBuiltIn("INTERVAL", LPAREN, testString, COMMA, testString, COMMA, testString, RPAREN);
    }


    @Test
    public void assertAggregateTemplate() {
        assertAggregateBuiltIn("CONCAT", LPAREN, testString, COMMA, testString, COMMA, testString, RPAREN);
    }


    private void assertDateTimeTemplate(String... nodes) {
        assertTerminalBuiltIn(DateTimeBuiltIn.class, nodes);
    }


    private void assertNullaryTemplate(String... nodes) {
        assertTerminalBuiltIn(NullaryBuiltIn.class, nodes);
    }


    private void assertAggregateBuiltIn(String... nodes) {
        assertTerminalBuiltIn(AggregateBuiltIn.class, nodes);
    }


    private void assertTerminalBuiltIn(Class<?> clazz, String... nodes) {
        String template = Arrays.stream(nodes).reduce(String::concat).orElseThrow();
        var parser = new GrammarParser(template);
        parser.Expression();
        var expression = parser.rootNode();

        assertEquals(clazz, expression.getClass());
        var children = expression.children().stream()
                .flatMap(child -> child instanceof ArgumentList
                        ? child.children().stream()
                        : Stream.of(child))
                .toList();

        // FunctionName, LPAREN, ArgumentList[], RPAREN
        assertEquals(nodes.length, children.size());

        for (int i = 0; i < nodes.length; i++) {
            assertEquals(nodes[i], children.get(i).getSource());
        }

    }
}
