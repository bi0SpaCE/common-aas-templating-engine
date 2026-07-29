package eu.bi0space.aas.templating.parser.expression.value;

public interface Value {
    default boolean isSameAs(Constant other) {
        return this.isNumber() && other.isNumber() || this.isString() && other.isString() || this.isBoolean() && other.isBoolean() || this.isServiceCall() && other.isServiceCall()
                || this.isAASReference() && other.isAASReference() || this.isTimeSeries() && other.isTimeSeries();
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


    default boolean isServiceCall() {
        return false;
    }


    default boolean isAASReference() {
        return false;
    }


    default boolean isDateTime() {return false;}


    default NumberConstant asNumberConstant() {
        return doThrow("Number");
    }


    default StringConstant asStringConstant() {
        return doThrow("String");
    }


    default BooleanConstant asBooleanConstant() {
        return doThrow("Boolean");
    }


    default TimeSeriesConstant<?> asTimeSeriesConstant() {
        return doThrow("Time Series");
    }


    default ServiceCallConstant asServiceCallConstant() {
        return doThrow("ServiceCall");
    }


    default AASReferenceConstant asAASReferenceConstant() {
        return doThrow("AAS Reference");
    }


    default DateTimeConstant asDateTimeConstant() {
        return doThrow("DateTimeConstant");
    }


    private <T> T doThrow(String notClassName) {
        throw new UnsupportedOperationException(String.format("%s cannot be represented as %s", this.getClass().getSimpleName(), notClassName));
    }
}
