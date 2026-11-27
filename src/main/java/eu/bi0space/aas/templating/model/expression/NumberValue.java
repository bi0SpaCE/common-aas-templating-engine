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

public record NumberValue(Number value) implements Value {

    public static NumberValue parseDouble(String doubleString) {
        return new NumberValue(Double.parseDouble(doubleString));
    }


    public static NumberValue parseLong(String longString) {
        return new NumberValue(Long.parseLong(longString));
    }


    /**
     * Whether this is an integer rather than a decimal number.
     *
     * @return true for integers
     */
    public boolean isIntegral() {
        return isIntegral(value);
    }


    /**
     * Whether a number is an integer rather than a decimal number, by its type: {@code 2.0} is a decimal.
     *
     * @param number the number
     * @return true for integers
     */
    public static boolean isIntegral(Number number) {
        return number instanceof Long || number instanceof Integer || number instanceof Short || number instanceof Byte;
    }


    /**
     * Compares two numbers by value, so {@code 1} equals {@code 1.0}.
     *
     * @param left the left number
     * @param right the right number
     * @return negative, zero or positive as left is less than, equal to or greater than right
     */
    public static int compare(NumberValue left, NumberValue right) {
        if (left.isIntegral() && right.isIntegral()) {
            return Long.compare(left.value.longValue(), right.value.longValue());
        }
        return Double.compare(left.value.doubleValue(), right.value.doubleValue());
    }
}
