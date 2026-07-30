package eu.bi0space.aas.templating.parser.expression.value;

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


    default boolean isAASReference() {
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


    default AASReferenceTemplateConstant asAASReferenceConstant() {
        return doThrow("AAS Reference");
    }


    default DateTimeTemplateConstant asDateTimeConstant() {
        return doThrow("DateTimeConstant");
    }


    default NamedArgumentTemplateConstant asNamedArgumentConstant() {
        return doThrow("StringConstantTupleConstant");
    }

    default AttributePathTemplateConstant asAttributePathConstant() {
        return doThrow("AttributePathConstant");
    }
    default IdShortPathTemplateConstant asIdShortPathConstant() {
        return doThrow("IdShortPathConstant");
    }


    private <T> T doThrow(String notClassName) {
        throw new UnsupportedOperationException(String.format("%s cannot be represented as %s", this.getClass().getSimpleName(), notClassName));
    }
}
