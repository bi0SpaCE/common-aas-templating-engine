package eu.bi0space.aas.templating.parser.expression.value;

import java.time.LocalDateTime;


public record DateTimeTemplateConstant(LocalDateTime dateTime) implements TemplateConstant {
}
