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
package eu.bi0space.aas.templating.model.expression;

import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;


public record DateTimeValue(Instant value) implements Value {

    public static DateTimeValue parseLocalDateTime(String localDateTimeString) {
        try {
            return new DateTimeValue(parseInstant(localDateTimeString));
        }
        catch (DateTimeParseException e) {
            throw new MalformedTemplateExpressionException(String.format("Invalid date time %s", localDateTimeString), e);
        }
    }


    /**
     * Parses a date time with time zone, or a local date time, which is read as UTC.
     *
     * @param text the date time
     * @return the instant
     * @throws DateTimeParseException if the text is no date time
     */
    public static Instant parseInstant(String text) {
        try {
            return OffsetDateTime.parse(text).toInstant();
        }
        catch (DateTimeParseException e) {
            return LocalDateTime.parse(text).toInstant(ZoneOffset.UTC);
        }
    }
}
