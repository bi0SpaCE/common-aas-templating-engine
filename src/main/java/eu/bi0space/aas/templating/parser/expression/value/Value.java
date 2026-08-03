package eu.bi0space.aas.templating.parser.expression.value;

import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;
import eu.bi0space.aas.templating.parser.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.TemplateExpression;
import eu.bi0space.aas.templating.parser.expression.value.aas.AttributePathValue;
import eu.bi0space.aas.templating.parser.expression.value.aas.NamedArgumentValue;

import java.time.LocalDateTime;
import java.util.Map;


public interface Value extends TemplateExpression {
    @Override
    default Value evaluate(EvaluationContext context) {
        return this;
    }


    default boolean isNumber() {
        return false;
    }


    default boolean isString() {
        return false;
    }


    default boolean isBoolean() {
        return false;
    }


    default boolean isTimeSeries() {
        return false;
    }


    default boolean isDateTime() {return false;}


    default boolean isNamedArgument() {
        return false;
    }


    default boolean isAttributePath() {
        return false;
    }


    default boolean isIdShortPath() {
        return false;
    }


    default Object value() {
        throw new UnsupportedOperationException("No direct value");
    }


    default Number asNumber() {
        return doThrow("Number");
    }


    default String asString() {
        return doThrow("String");
    }


    default Boolean asBoolean() {
        return doThrow("Boolean");
    }


    default Map<Number, Object> asTimeSeries() {
        return doThrow("Time Series");
    }


    default LocalDateTime asLocalDateTime() {
        return doThrow("LocalDateTime");
    }


    default NamedArgumentValue asNamedArgumentValue() {
        return doThrow("NamedArgumentValue");
    }


    default AttributePathValue asAttributePathConstant() {
        return doThrow("AttributePathValue");
    }


    default IdShortPath asIdShortPath() {return doThrow("IdShortPath");}


    private <T> T doThrow(String notClassName) {
        throw new UnsupportedOperationException(String.format("%s cannot be represented as %s", this.getClass().getSimpleName(), notClassName));
    }
}
