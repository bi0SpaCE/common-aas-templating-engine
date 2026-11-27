/*
 * Copyright (c) 2024 Fraunhofer IOSB, eine rechtlich nicht selbstaendige
 * Einrichtung der Fraunhofer-Gesellschaft zur Foerderung der angewandten
 * Forschung e.V.
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package eu.bi0space.aas.templating.context;

import de.fraunhofer.iosb.ilt.faaast.service.util.ReflectionHelper;
import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.model.expression.BooleanValue;
import eu.bi0space.aas.templating.model.expression.DateTimeValue;
import eu.bi0space.aas.templating.model.expression.NumberValue;
import eu.bi0space.aas.templating.model.expression.OtherValue;
import eu.bi0space.aas.templating.model.expression.StringValue;
import eu.bi0space.aas.templating.model.expression.Value;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import javax.annotation.Nullable;
import org.eclipse.digitaltwin.aas4j.v3.model.DataTypeDefXsd;
import org.eclipse.digitaltwin.aas4j.v3.model.Property;
import org.eclipse.digitaltwin.aas4j.v3.model.Referable;


/**
 * Reads an attribute such as {@code #value} or {@code #idShort} of an element as typed {@link Value}.
 */
public final class AttributeReader {

    private AttributeReader() {}


    /**
     * Reads an attribute. The value of a {@link Property} is converted according to its value type.
     *
     * @param element the element to read from
     * @param attributeName the name of the attribute
     * @return the attribute as typed value
     * @throws NoSuchFieldException if the element has no such attribute
     * @throws IllegalAccessException if the attribute cannot be read
     */
    public static Value read(Referable element, String attributeName) throws NoSuchFieldException, IllegalAccessException {
        if (element instanceof Property property && "value".equals(attributeName)) {
            return fromXsd(property.getValueType(), require(property.getValue(), element, attributeName));
        }
        Object attribute = ReflectionHelper.getField(element, attributeName, ReflectionHelper.findField(element, attributeName).getType());
        return switch (require(attribute, element, attributeName)) {
            case String s -> new StringValue(s);
            case Boolean b -> new BooleanValue(b);
            case Long n -> new NumberValue(n);
            case Integer n -> new NumberValue(n.longValue());
            case Number n -> new NumberValue(n.doubleValue());
            case Enum<?> e -> new StringValue(e.name());
            default -> new OtherValue(attribute);
        };
    }


    /**
     * Converts the text of an XML schema typed value.
     *
     * @param type the value type, {@code null} is read as string
     * @param text the value as text
     * @return the typed value
     */
    public static Value fromXsd(@Nullable DataTypeDefXsd type, String text) {
        if (type == null) {
            return new StringValue(text);
        }
        try {
            return switch (type) {
                case BYTE, SHORT, INT, LONG, INTEGER, UNSIGNED_BYTE, UNSIGNED_SHORT, UNSIGNED_INT, UNSIGNED_LONG, POSITIVE_INTEGER, NON_NEGATIVE_INTEGER,
                        NEGATIVE_INTEGER, NON_POSITIVE_INTEGER ->
                    new NumberValue(Long.parseLong(text.strip()));
                case FLOAT, DOUBLE, DECIMAL -> new NumberValue(parseDouble(text.strip()));
                case BOOLEAN -> new BooleanValue(parseBoolean(text.strip()));
                case DATE_TIME -> new DateTimeValue(parseDateTime(text.strip()));
                default -> new StringValue(text);
            };
        }
        catch (NumberFormatException | DateTimeParseException e) {
            throw new MalformedTemplateExpressionException(String.format("'%s' is not a valid %s", text, type), e);
        }
    }


    private static <T> T require(@Nullable T value, Referable element, String attributeName) {
        if (value == null) {
            throw new MalformedTemplateExpressionException(String.format("%s#%s is not set", element.getIdShort(), attributeName));
        }
        return value;
    }


    private static double parseDouble(String text) {
        return switch (text) {
            case "INF" -> Double.POSITIVE_INFINITY;
            case "-INF" -> Double.NEGATIVE_INFINITY;
            default -> Double.parseDouble(text);
        };
    }


    private static boolean parseBoolean(String text) {
        return switch (text) {
            case "true", "1" -> true;
            case "false", "0" -> false;
            default -> throw new NumberFormatException(text);
        };
    }


    private static Instant parseDateTime(String text) {
        try {
            return Instant.parse(text);
        }
        catch (DateTimeParseException e) {
            // xs:dateTime without time zone
            return LocalDateTime.parse(text).toInstant(ZoneOffset.UTC);
        }
    }
}
