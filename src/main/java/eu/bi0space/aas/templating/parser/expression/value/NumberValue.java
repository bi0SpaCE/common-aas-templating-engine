package eu.bi0space.aas.templating.parser.expression.value;

import java.math.BigDecimal;


public record NumberValue(Number value) implements Value {

    public static NumberValue parseDouble(String doubleString) {
        return new NumberValue(Double.parseDouble(doubleString));
    }


    public static NumberValue parseLong(String longString) {
        return new NumberValue(Long.parseLong(longString));
    }


    @Override
    public boolean isNumber() {
        return true;
    }


    @Override
    public Number asNumber() {
        return value;
    }


    @Override
    public String toString() {
        BigDecimal bd = new BigDecimal(value.toString());   // parse exact textual value
        bd = bd.stripTrailingZeros();
        return bd.toPlainString();
    }
}
