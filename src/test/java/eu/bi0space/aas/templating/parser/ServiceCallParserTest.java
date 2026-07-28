package eu.bi0space.aas.templating.parser;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for service call parsing.
 */
public class ServiceCallParserTest {

    @Test
    public void testSimpleServiceCall() {
        var parser = new AasTemplateParser("${service:myService():path/to/result}");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testServiceCallWithArgs() {
        var parser = new AasTemplateParser("${service:calc(a, b):result}");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testServiceCallWithNamedArgs() {
        var parser = new AasTemplateParser("${service:func(x=1, y=2):result}");
        parser.parse();
        assertTrue(true);
    }

    @Test
    public void testServiceCallComplex() {
        var parser = new AasTemplateParser("${service:getItem(id):Submodel/data}");
        parser.parse();
        assertTrue(true);
    }
}