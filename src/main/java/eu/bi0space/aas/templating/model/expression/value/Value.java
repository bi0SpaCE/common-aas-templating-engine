package eu.bi0space.aas.templating.model.expression.value;

import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;
import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.model.expression.TemplateExpression;
import eu.bi0space.aas.templating.model.expression.value.internal.aas.AasContext;
import eu.bi0space.aas.templating.model.expression.value.internal.aas.AttributePathValue;
import eu.bi0space.aas.templating.model.expression.value.internal.aas.NamedArgumentValue;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;

import java.time.LocalDateTime;
import java.util.Map;


public interface Value extends TemplateExpression {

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


    default boolean isDateTime() {
        return false;
    }


    default boolean isNamedArgument() {
        return false;
    }


    default boolean isAttributePath() {
        return false;
    }


    default boolean isIdShortPath() {
        return false;
    }


    default boolean isAasContext() {return false;}


    default boolean isSubmodelElement() {
        return false;
    }


    default Object value() {
        throw new UnsupportedOperationException("No direct value");
    }


    /**
     * Compares two {@code Value} objects.
     *
     * @param other the {@code Value} to be compared.
     * @return the value {@code 0} if {@code other} is equal to this {@code Value}; a value less than {@code 0} if this {@code Value} is less than {@code other}; and a value
     *         greater than {@code 0} if this {@code Value} is greater than {@code other}.
     * @throws MalformedTemplateExpressionException if the values are not of the same type
     * @throws UnsupportedOperationException if comparing two values of this type is not possible
     */
    default int compareTo(Value other) {
        throw new UnsupportedOperationException("Not directly comparable");
    }


    /**
     * Computes the distance between the two {@code Value} objects.
     *
     * @param other the {@code Value} to calculate the distance to.
     * @return the distance between the two {@code Value}s. The scale of this distance depends on the concrete type. For example, the distance between two doubles x and y is
     *         measured as |x-y|.
     * @throws MalformedTemplateExpressionException if the values are not of the same type
     * @throws UnsupportedOperationException if calculating the distance of the two values is not possible
     */
    default double distanceTo(Value other) {
        throw new UnsupportedOperationException("Not directly comparable");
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


    default Map<DateTimeValue, Double> asTimeSeries() {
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


    default AasContext asAasContext() {
        return doThrow("IdShortPath");
    }


    default SubmodelElement asSubmodelElement() {
        return doThrow("SubmodelElement");
    }


    private <T> T doThrow(String notClassName) {
        throw new UnsupportedOperationException(String.format("%s cannot be represented as %s", this.getClass().getSimpleName(), notClassName));
    }
}
