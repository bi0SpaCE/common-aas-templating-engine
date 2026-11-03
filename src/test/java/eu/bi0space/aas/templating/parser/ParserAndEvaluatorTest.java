package eu.bi0space.aas.templating.parser;

import de.fraunhofer.iosb.ilt.faaast.service.Service;
import de.fraunhofer.iosb.ilt.faaast.service.assetconnection.AssetConnectionException;
import de.fraunhofer.iosb.ilt.faaast.service.exception.ConfigurationException;
import de.fraunhofer.iosb.ilt.faaast.service.exception.MessageBusException;
import de.fraunhofer.iosb.ilt.faaast.service.model.exception.PersistenceException;
import de.fraunhofer.iosb.ilt.faaast.service.starter.util.ServiceConfigHelper;
import eu.bi0space.aas.templating.context.EvaluationContextImpl;
import eu.bi0space.aas.templating.context.scope.DppContext;
import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.parser.expression.TemplateExpression;
import eu.bi0space.aas.templating.parser.expression.value.NumberValue;
import eu.bi0space.aas.templating.parser.expression.value.Value;
import eu.bi0space.aas.templating.visitor.TemplateExpressionEvaluator;
import org.eclipse.digitaltwin.aas4j.v3.model.KeyTypes;
import org.eclipse.digitaltwin.aas4j.v3.model.Reference;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultKey;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultReference;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.AbstractMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;


public class ParserAndEvaluatorTest {

    private Object eval(String source) throws EnvironmentCommunicationException {
        var parser = new TemplateExpressionParser(source);
        TemplateExpression templateExpression = parser.parseExpression();
        Value result;
        try {
            result = templateExpression.accept(
                    new TemplateExpressionEvaluator(new EvaluationContextImpl(new DppContext(asSubmodelReference("bi0space-process"), asSubmodelReference("bi0space-batch"),
                            Instant.now(), Instant.MAX, 42.0, "liters", asSubmodelReference("bi0space-dpp")),
                            new Service(ServiceConfigHelper.getDefaultServiceConfig()))));
        }
        catch (MessageBusException | ConfigurationException | PersistenceException | AssetConnectionException e) {
            throw new RuntimeException(e);
        }
        return result.value();
    }


    private Reference asSubmodelReference(String id) {
        return new DefaultReference.Builder()
                .keys(List.of(new DefaultKey.Builder().type(KeyTypes.SUBMODEL).value(id).build()))
                .build();
    }


    @Test
    public void testIntegerConstant() throws EnvironmentCommunicationException {
        assertEquals(42L, eval("42"));
    }


    @Test
    public void testProcessReference() {
        try {
            eval("${process:thus.one.idshort#value}");
            fail();
        }
        catch (EnvironmentCommunicationException expected) {
        }
    }


    @Test
    public void testNumberConstant() throws EnvironmentCommunicationException {
        assertEquals(3.14, eval("3.14"));
    }


    @Test
    public void testStringConstant() throws EnvironmentCommunicationException {
        assertEquals("Hello World", eval("'Hello World'"));
    }


    @Test
    public void testBooleanTrue() throws EnvironmentCommunicationException {
        assertEquals(true, eval("true"));
    }


    @Test
    public void testBooleanFalse() throws EnvironmentCommunicationException {
        assertEquals(false, eval("false"));
    }


    @Test
    public void testTimeSeries() throws EnvironmentCommunicationException {
        List<Map.Entry<NumberValue, NumberValue>> expected = List.of(
                new AbstractMap.SimpleEntry<>(new NumberValue(0L), new NumberValue(42.)),
                new AbstractMap.SimpleEntry<>(new NumberValue(1L), new NumberValue(0.0)));

        assertEquals(expected, eval("[(0, 42.0), (1, 0.0)]"));
    }


    @Test
    public void testYearBuiltIn() throws EnvironmentCommunicationException {
        assertEquals(2026, eval("YEAR('2026-07-30T11:17:18')"));
    }


    @Test
    public void testMaxAggregate() throws EnvironmentCommunicationException {
        assertEquals(4.0, eval("MAX(1, 2, 3.5, 4)"));
    }


    @Test
    public void testMinAggregate() throws EnvironmentCommunicationException {
        assertEquals(1.5, eval("MIN(1.5, 2, 3, 4)"));
    }


    @Test
    public void testConcat() throws EnvironmentCommunicationException {
        assertEquals("Serie-A", eval("CONCAT('Serie-', 'A')"));
    }


    @Test
    public void testIntegral() throws EnvironmentCommunicationException {
        assertEquals(9.5, eval("INTEGRAL([(0, 0.0), (1, 2.0), (3, 4.0), (4, 1.0)])"));
    }


    @Test
    public void testIntegralWithDateTimes() throws EnvironmentCommunicationException {
        double actual = (double) eval("INTEGRAL([(2026-01-01T00:00:00Z, 0.0), (2026-01-01T23:59:59Z, 1.0),(2026-01-02T00:00:00Z, 999.0), (2026-12-31T23:59:59Z, "
                + "999.0)])");
        double expected = 0.5 / 365 + (364 * 999.0) / 365;
        // Due to rounding errors and the step from 2026-01-01T23:59:59Z to 2026-01-02T00:00:00Z, we only look at two digits after the decimal point
        assertEquals(Math.round(expected * 100), Math.round(actual * 100));
    }


    @Test
    public void testIntegralWithNegativeValues() throws EnvironmentCommunicationException {
        assertEquals(4.5, eval("INTEGRAL([(0, -2.0), (1, 0.0), (2, 3.0), (4, 1.0)])"));
    }


    @Test
    public void testIntegralSinglePoint() throws EnvironmentCommunicationException {
        assertEquals(0.0, eval("INTEGRAL([(5, 42.0)])"));
    }


    @Test
    public void testIntegralHalfWidthSegment() throws EnvironmentCommunicationException {
        assertEquals(9.5, eval("INTEGRAL([(0, 1.0), (2, 3.0), (2.5, 9.0), (3, 1.0)])"));
    }


    @Test
    public void testPrecedence() throws EnvironmentCommunicationException {
        assertEquals(14.0, eval("2 + 3 * 4"));
    }


    @Test
    public void testParenthesizedArithmetic() throws EnvironmentCommunicationException {
        assertEquals(2.5, eval("(10 - 5) / 2"));
    }


    @Test
    public void testUnaryMinus() throws EnvironmentCommunicationException {
        assertEquals(-5L, eval("-5"));
    }


    @Test
    public void testModulo() throws EnvironmentCommunicationException {
        assertEquals(0., eval("300 % 100"));
    }


    @Test
    public void testGreaterThan() throws EnvironmentCommunicationException {
        assertEquals(false, eval("80 > 80"));
    }


    @Test
    public void testLessOrEqual() throws EnvironmentCommunicationException {
        assertEquals(true, eval("100 <= 100"));
    }


    @Test
    public void testStringEquality() throws EnvironmentCommunicationException {
        assertEquals(true, eval("'OK' = 'OK'"));
    }


    @Test
    public void testLogicalAnd() throws EnvironmentCommunicationException {
        assertEquals(true, eval("25 > 20 & 25 < 30"));
    }


    @Test
    public void testLogicalOr() throws EnvironmentCommunicationException {
        assertEquals(true, eval("false | true"));
    }


    @Test
    public void testLogicalNot() throws EnvironmentCommunicationException {
        assertEquals(false, eval("!true"));
    }


    @Test
    public void testTernaryHot() throws EnvironmentCommunicationException {
        assertEquals("Heiß", eval("120 > 100 ? 'Heiß' : 'Normal'"));
    }


    @Test
    public void testTernaryNormal() throws EnvironmentCommunicationException {
        assertEquals("Normal", eval("50 > 100 ? 'Heiß' : 'Normal'"));
    }


    @Test
    @Disabled("Service calls unimplemented")
    public void testServiceCall() throws EnvironmentCommunicationException {
        assertEquals("unknown::todo", eval("${service:weatherApi(city='Berlin'):temperature#value}"));
    }


    @Test
    public void testNestedConcatWithYear() throws EnvironmentCommunicationException {
        assertEquals("Bericht-2026-7",
                eval("CONCAT('Bericht-', YEAR('2026-07-30T11:17:18'), '-', 7)"));
    }


    @Test
    public void testNestedArithmetic() throws EnvironmentCommunicationException {
        assertEquals(5., eval("(2 * 2 + 1) / 1"));
    }


    @Test
    public void testNestedArithmetic2() throws EnvironmentCommunicationException {
        assertEquals(1.5, eval("2 * 3 / 4 % 5"));
    }
}
