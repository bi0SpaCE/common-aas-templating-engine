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

import de.fraunhofer.iosb.ilt.faaast.service.util.DeepCopyHelper;
import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.model.expression.BooleanValue;
import eu.bi0space.aas.templating.model.expression.DateTimeValue;
import eu.bi0space.aas.templating.model.expression.NumberValue;
import eu.bi0space.aas.templating.model.expression.OtherValue;
import eu.bi0space.aas.templating.model.expression.StringValue;
import eu.bi0space.aas.templating.model.expression.SubmodelElementValue;
import eu.bi0space.aas.templating.model.expression.TimeSeriesValue;
import eu.bi0space.aas.templating.model.expression.Value;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.eclipse.digitaltwin.aas4j.v3.model.DataTypeDefXsd;
import org.eclipse.digitaltwin.aas4j.v3.model.OperationVariable;
import org.eclipse.digitaltwin.aas4j.v3.model.Referable;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultOperationVariable;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultProperty;


/**
 * Converts evaluated service arguments into operation variables, the inverse of {@link AttributeReader}.
 */
public final class OperationArguments {

    private OperationArguments() {}


    public static List<OperationVariable> assign(List<OperationVariable> toAssign, Map<String, Value> values) {
        List<OperationVariable> assigned = new ArrayList<>(toAssign);

        values.forEach((name, value) -> {
            if (contains(toAssign, name)) {
                assigned.add(toVariable(name, value));
            }
        });

        return assigned;
    }


    private static boolean contains(List<OperationVariable> container, String name) {
        return container.stream()
                .map(OperationVariable::getValue)
                .map(Referable::getIdShort)
                .anyMatch(name::equals);
    }


    /**
     * Converts named arguments into input variables. Each variable carries the argument name as idShort.
     *
     * @param arguments the arguments by name
     * @return the input variables
     * @throws MalformedTemplateExpressionException if an argument cannot be passed to a service
     */
    public static OperationVariable[] toVariables(Map<String, Value> arguments) {
        return arguments.entrySet().stream()
                .map(arg -> toVariable(arg.getKey(), arg.getValue()))
                .toArray(OperationVariable[]::new);
    }


    private static OperationVariable toVariable(String name, Value value) {
        return new DefaultOperationVariable.Builder()
                .value(toSubmodelElement(name, value))
                .build();
    }


    /**
     * Converts a value into a submodel element. Simple values become typed properties, time series a list and elements
     * a copy, so the referenced element is not modified.
     *
     * @param idShort the idShort of the result
     * @param value the value
     * @return the submodel element
     * @throws MalformedTemplateExpressionException if the value cannot be passed to a service
     */
    public static SubmodelElement toSubmodelElement(String idShort, Value value) {
        SubmodelElement element = switch (value) {
            case StringValue(String string) -> property(DataTypeDefXsd.STRING, string);
            case BooleanValue(Boolean bool) -> property(DataTypeDefXsd.BOOLEAN, bool.toString());
            case DateTimeValue(Instant instant) -> property(DataTypeDefXsd.DATE_TIME, DateTimeFormatter.ISO_INSTANT.format(instant));
            case NumberValue number when number.isIntegral() -> property(DataTypeDefXsd.LONG, number.value().toString());
            case NumberValue number -> property(DataTypeDefXsd.DOUBLE, xsdDouble(number.value().doubleValue()));
            case TimeSeriesValue series -> series.toSubmodelElement();
            case SubmodelElementValue(SubmodelElement original) -> DeepCopyHelper.deepCopy(original);
            case OtherValue other -> throw new MalformedTemplateExpressionException(
                    String.format("Argument %s cannot be passed to a service: %s", idShort, other.value()));
        };
        element.setIdShort(idShort);
        return element;
    }


    private static SubmodelElement property(DataTypeDefXsd valueType, String value) {
        return new DefaultProperty.Builder()
                .valueType(valueType)
                .value(value)
                .build();
    }


    private static String xsdDouble(double number) {
        if (Double.isInfinite(number)) {
            return number > 0 ? "INF" : "-INF";
        }
        return Double.toString(number);
    }
}
