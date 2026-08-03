package eu.bi0space.aas.templating.parser.expression.value;

import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;
import eu.bi0space.aas.templating.parser.expression.value.aas.AttributePathTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.aas.NamedArgumentTemplateConstant;

import java.time.LocalDateTime;
import java.util.Map;


public interface Value {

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


    default Map<Double, Object> asTimeSeries() {
        return doThrow("Time Series");
    }


    default LocalDateTime asLocalDateTime() {
        return doThrow("DateTimeConstant");
    }


    default NamedArgumentTemplateConstant asNamedArgumentTemplateConstant() {
        return doThrow("StringConstantTupleConstant");
    }


    default AttributePathTemplateConstant asAttributePathConstant() {
        return doThrow("AttributePathConstant");
    }


    default IdShortPath asIdShortPath() {
        return doThrow("IdShortPathConstant");
    }


    private <T> T doThrow(String notClassName) {
        throw new UnsupportedOperationException(String.format("%s cannot be represented as %s", this.getClass().getSimpleName(), notClassName));
    }
}
