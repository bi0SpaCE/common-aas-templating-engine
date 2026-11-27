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
package eu.bi0space.aas.templating.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import de.fraunhofer.iosb.ilt.faaast.service.Service;
import de.fraunhofer.iosb.ilt.faaast.service.starter.util.ServiceConfigHelper;
import eu.bi0space.aas.templating.TemplatingEngine;
import eu.bi0space.aas.templating.context.Constants;
import eu.bi0space.aas.templating.context.EvaluationContextImpl;
import eu.bi0space.aas.templating.context.scope.DppContext;
import eu.bi0space.aas.templating.context.scope.TemplateContext;
import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.eclipse.digitaltwin.aas4j.v3.model.DataTypeDefXsd;
import org.eclipse.digitaltwin.aas4j.v3.model.KeyTypes;
import org.eclipse.digitaltwin.aas4j.v3.model.OperationVariable;
import org.eclipse.digitaltwin.aas4j.v3.model.Property;
import org.eclipse.digitaltwin.aas4j.v3.model.Qualifier;
import org.eclipse.digitaltwin.aas4j.v3.model.ReferenceTypes;
import org.eclipse.digitaltwin.aas4j.v3.model.Submodel;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElementCollection;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultKey;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultProperty;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultQualifier;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultReference;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultSubmodel;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultSubmodelElementCollection;
import org.junit.jupiter.api.Test;

public class AasExpressionTest {

    private final Map<String, String> lastServiceArguments = new HashMap<>();

    private static Property property(String idShort, String value) {
        return property(idShort, DataTypeDefXsd.STRING, value);
    }


    private static Property property(String idShort, DataTypeDefXsd valueType, String value) {
        return new DefaultProperty.Builder()
                .idShort(idShort)
                .valueType(valueType)
                .value(value)
                .build();
    }


    private static Property computed(String idShort, String expression) {
        return new DefaultProperty.Builder()
                .idShort(idShort)
                .valueType(DataTypeDefXsd.STRING)
                .qualifiers(new DefaultQualifier.Builder()
                        .type("Expression")
                        .valueType(DataTypeDefXsd.STRING)
                        .value(expression)
                        .semanticId(new DefaultReference.Builder()
                                .type(ReferenceTypes.EXTERNAL_REFERENCE)
                                .keys(new DefaultKey.Builder()
                                        .type(KeyTypes.GLOBAL_REFERENCE)
                                        .value(Constants.TEMPLATE_EXPRESSION_QUALIFIER.value())
                                        .build())
                                .build())
                        .build())
                .build();
    }


    private static Property computedAfterOtherQualifier(String idShort, String expression) {
        Property property = computed(idShort, expression);
        var qualifiers = new ArrayList<Qualifier>();
        qualifiers.add(new DefaultQualifier.Builder()
                .type("Cardinality")
                .valueType(DataTypeDefXsd.STRING)
                .value("One")
                .build());
        qualifiers.addAll(property.getQualifiers());
        property.setQualifiers(qualifiers);
        return property;
    }


    private static SubmodelElementCollection collection(String idShort, SubmodelElement... elements) {
        return new DefaultSubmodelElementCollection.Builder()
                .idShort(idShort)
                .value(List.of(elements))
                .build();
    }


    private static Submodel submodel(String id, SubmodelElement... elements) {
        return new DefaultSubmodel.Builder()
                .id(id)
                .idShort(id)
                .submodelElements(List.of(elements))
                .build();
    }


    private static TemplateContext dppContext() {
        return new DppContext(
                submodel("process", property("Temperature", DataTypeDefXsd.DOUBLE, "21.5"), property("Ok", DataTypeDefXsd.BOOLEAN, "true"),
                        property("Start", DataTypeDefXsd.DATE_TIME, "2026-07-30T11:17:18Z"), property("Broken", DataTypeDefXsd.INT, "x")),
                submodel("batch", collection("Info", property("Lot", "L-42"))),
                submodel("dpp", property("Temperature", DataTypeDefXsd.INT, "30"), computed("Computed", "1 + 2"), computed("Loop", "${dpp:Loop#value}"),
                        computedAfterOtherQualifier("Later", "2 * 3")));
    }


    private Object eval(TemplateContext templateContext, String source) throws Exception {
        EvaluationContextImpl context = new EvaluationContextImpl(templateContext, new Service(ServiceConfigHelper.getDefaultServiceConfig()));
        context.registerService("weather", variables -> {
            lastServiceArguments.clear();
            lastServiceArguments.putAll(toMap(variables));
            return new eu.bi0space.aas.templating.model.expression.SubmodelElementValue(
                    collection("Weather", property("Temperature", "12"), collection("Wind", property("Speed", DataTypeDefXsd.INT, "7"))));
        });
        context.registerService("answer", variables -> new eu.bi0space.aas.templating.model.expression.NumberValue(41L));
        return new TemplatingEngine(context).evaluate(source).value();
    }


    private Object eval(String source) throws Exception {
        return eval(dppContext(), source);
    }


    private static Map<String, String> toMap(OperationVariable[] variables) {
        return Arrays.stream(variables)
                .map(OperationVariable::getValue)
                .map(Property.class::cast)
                .collect(Collectors.toMap(Property::getIdShort, Property::getValue));
    }


    @Test
    public void testProcessReferenceField() throws Exception {
        assertEquals(21.5, eval("${process:Temperature#value}"));
    }


    @Test
    public void testBatchReferenceNestedPath() throws Exception {
        assertEquals("L-42", eval("${batch:Info.Lot#value}"));
    }


    @Test
    public void testDppReferenceWithoutField() throws Exception {
        Property property = assertInstanceOf(Property.class, eval("${dpp:Temperature}"));
        assertEquals("30", property.getValue());
    }


    @Test
    public void testThisReferenceIsDppInDppContext() throws Exception {
        assertEquals(30L, eval("${this:Temperature#value}"));
    }


    @Test
    public void testTransitiveExpression() throws Exception {
        assertEquals(3L, eval("${dpp:Computed#value}"));
    }


    @Test
    public void testDppReferenceOutOfScope() {
        TemplateContext noDpp = new TemplateContext(submodel("process"), submodel("batch"));
        assertThrows(MalformedTemplateExpressionException.class, () -> eval(noDpp, "${dpp:Temperature#value}"));
    }


    @Test
    public void testMissingReference() {
        assertThrows(MalformedTemplateExpressionException.class, () -> eval("${process:Missing#value}"));
    }


    @Test
    public void testServiceCallWithoutArguments() throws Exception {
        assertInstanceOf(SubmodelElementCollection.class, eval("${service:weather()}"));
        assertEquals(Map.of(), lastServiceArguments);
    }


    @Test
    public void testServiceCallNamedArguments() throws Exception {
        eval("${service:weather(city='Berlin', days=3)}");
        assertEquals(Map.of("city", "Berlin", "days", "3"), lastServiceArguments);
    }


    @Test
    public void testServiceCallNamedArgumentExpression() throws Exception {
        eval("${service:weather(days=1 + 2)}");
        assertEquals(Map.of("days", "3"), lastServiceArguments);
    }


    @Test
    public void testServiceCallPath() throws Exception {
        Property property = assertInstanceOf(Property.class, eval("${service:weather(city='Berlin'):Weather.Wind.Speed}"));
        assertEquals("7", property.getValue());
    }


    @Test
    public void testServiceCallInArithmetic() throws Exception {
        assertEquals(42L, eval("${service:answer()} + 1"));
    }


    @Test
    public void testTypeErrors() {
        for (String source: List.of("1 + 'a'", "!5", "-'a'", "'a' < 'b'", "1 & true", "5 ? 1 : 2", "MAX('a', 'b')", "TIME_AVG(1)", "YEAR(1)")) {
            assertThrows(MalformedTemplateExpressionException.class, () -> eval(source), source);
        }
    }


    @Test
    public void testTypedPropertyValues() throws Exception {
        assertEquals(22.5, eval("${process:Temperature#value} + 1"));
        assertEquals(true, eval("${process:Ok#value}"));
        assertEquals(2026L, eval("YEAR(${process:Start#value})"));
        assertEquals(31L, eval("${dpp:Temperature#value} + 1"));
    }


    @Test
    public void testOtherAttribute() throws Exception {
        assertEquals("Lot", eval("${batch:Info.Lot#idShort}"));
    }


    @Test
    public void testInvalidTypedValue() {
        assertThrows(MalformedTemplateExpressionException.class, () -> eval("${process:Broken#value}"));
    }


    @Test
    public void testServiceCallPathAttribute() throws Exception {
        assertEquals(7L, eval("${service:weather():Weather.Wind.Speed#value}"));
    }


    @Test
    public void testServiceCallDuplicateArgument() {
        assertThrows(MalformedTemplateExpressionException.class, () -> eval("${service:weather(city='Berlin', city='Paris')}"));
    }


    @Test
    public void testExpressionQualifierNotFirst() throws Exception {
        assertEquals(6L, eval("${dpp:Later#value}"));
    }


    @Test
    public void testAttributeOfComputedElement() throws Exception {
        assertEquals("Computed", eval("${dpp:Computed#idShort}"));
    }


    @Test
    public void testCyclicExpression() {
        assertThrows(MalformedTemplateExpressionException.class, () -> eval("${dpp:Loop#value}"));
    }


    @Test
    public void testShortCircuitSkipsReference() throws Exception {
        assertEquals(true, eval("true | ${process:Missing#value}"));
    }
}
