package eu.bi0space.aas.templating.parser.expression.value;

import java.math.BigDecimal;


public record NumberTemplateConstant(Number value) implements TemplateConstant {

    public static NumberTemplateConstant parseDouble(String doubleString) {
        return new NumberTemplateConstant(Double.parseDouble(doubleString));
    }


    public static NumberTemplateConstant parseLong(String longString) {
        return new NumberTemplateConstant(Long.parseLong(longString));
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
