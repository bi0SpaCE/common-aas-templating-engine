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
package eu.bi0space.aas.templating.model.expression.function.datetime;

import eu.bi0space.aas.templating.model.expression.DateTimeValue;
import eu.bi0space.aas.templating.model.expression.NumberValue;
import eu.bi0space.aas.templating.model.expression.StringValue;
import eu.bi0space.aas.templating.model.expression.UnaryFunction;
import eu.bi0space.aas.templating.model.expression.Value;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.List;


/**
 * Extracts a field from a date time, given as date time (in UTC) or as local date time string.
 */
public interface DateTimeFunction extends UnaryFunction {

    int extract(LocalDateTime dateTime);


    @Override
    default Value apply(Value value) {
        return switch (value) {
            case DateTimeValue(Instant instant) -> new NumberValue((long) extract(LocalDateTime.ofInstant(instant, ZoneOffset.UTC)));
            case StringValue(String text) -> new NumberValue((long) extract(parse(text)));
            default -> throw unsupported(List.of(value));
        };
    }


    private LocalDateTime parse(String text) {
        try {
            return LocalDateTime.ofInstant(DateTimeValue.parseInstant(text), ZoneOffset.UTC);
        }
        catch (DateTimeParseException e) {
            throw unsupported(List.of(new StringValue(text)));
        }
    }
}
