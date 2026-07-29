package eu.bi0space.aas.templating.parser.expression.value;

public interface Value {
    default boolean isSameAs(TemplateConstant other) {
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


    default NumberTemplateConstant asNumberConstant() {
        return doThrow("Number");
    }


    default StringTemplateConstant asStringConstant() {
        return doThrow("String");
    }


    default BooleanTemplateConstant asBooleanConstant() {
        return doThrow("Boolean");
    }


    default TimeSeriesTemplateConstant<?> asTimeSeriesConstant() {
        return doThrow("Time Series");
    }


    default ServiceCallTemplateConstant asServiceCallConstant() {
        return doThrow("ServiceCall");
    }


    default AASReferenceTemplateConstant asAASReferenceConstant() {
        return doThrow("AAS Reference");
    }


    default DateTimeTemplateConstant asDateTimeConstant() {
        return doThrow("DateTimeConstant");
    }


    private <T> T doThrow(String notClassName) {
        throw new UnsupportedOperationException(String.format("%s cannot be represented as %s", this.getClass().getSimpleName(), notClassName));
    }
}
