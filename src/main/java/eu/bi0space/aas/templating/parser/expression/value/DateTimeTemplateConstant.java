package eu.bi0space.aas.templating.parser.expression.value;

import java.time.LocalDateTime;


public record DateTimeTemplateConstant(LocalDateTime value) implements TemplateConstant {
    @Override
    public boolean isDateTime() {
        return true;
    }


    @Override
    public LocalDateTime asLocalDateTime() {
        return value;
    }


}
