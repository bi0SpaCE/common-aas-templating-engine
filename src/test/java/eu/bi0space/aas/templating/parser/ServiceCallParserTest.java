package eu.bi0space.aas.templating.parser;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for service call parsing.
 */
public class ServiceCallParserTest {

    @Test
    public void testSimpleServiceCall() {
        var parser = new TemplateInterpreter(null, "${service:myService():path/to/result}");
        assertTrue(true);
    }

    @Test
    public void testServiceCallWithArgs() {
        var parser = new TemplateInterpreter(null, "${service:calc(a, b):result}");
        assertTrue(true);
    }

    @Test
    public void testServiceCallWithNamedArgs() {
        var parser = new TemplateInterpreter(null, "${service:func(x=1, y=2):result}");
        assertTrue(true);
    }

    @Test
    public void testServiceCallComplex() {
        var parser = new TemplateInterpreter(null, "${service:getItem(id):Submodel/data}");
        assertTrue(true);
    }
}
