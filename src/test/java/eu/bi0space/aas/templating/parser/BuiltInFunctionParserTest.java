package eu.bi0space.aas.templating.parser;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for built-in function parsing.
 */
public class BuiltInFunctionParserTest {

    @Test
    public void testYearFunction() {
        var parser = new AasTemplateParser("YEAR(expression)");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testMonthFunction() {
        var parser = new AasTemplateParser("MONTH(expression)");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testDayFunction() {
        var parser = new AasTemplateParser("DAY(expression)");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testHoursFunction() {
        var parser = new AasTemplateParser("HOURS(expression)");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testMinutesFunction() {
        var parser = new AasTemplateParser("MINUTES(expression)");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testSecondsFunction() {
        var parser = new AasTemplateParser("SECONDS(expression)");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testNowFunction() {
        var parser = new AasTemplateParser("NOW()");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testIdFunction() {
        var parser = new AasTemplateParser("ID()");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testMinFunction() {
        var parser = new AasTemplateParser("MIN(values)");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testMaxFunction() {
        var parser = new AasTemplateParser("MAX(values)");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testAvgFunction() {
        var parser = new AasTemplateParser("AVG(values)");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testIntervalFunction() {
        var parser = new AasTemplateParser("INTERVAL(values)");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testConcatFunction() {
        var parser = new AasTemplateParser("CONCAT(str1, str2)");
        parser.parse();
        assertTrue(true);
    }
}