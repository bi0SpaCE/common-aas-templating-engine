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
import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.context.EvaluationContextImpl;
import eu.bi0space.aas.templating.context.scope.DPPContext;
import eu.bi0space.aas.templating.context.scope.TemplateContext;
import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.helper.DPPHelper;
import eu.bi0space.aas.templating.model.expression.NumberValue;
import eu.bi0space.aas.templating.model.expression.SubmodelElementValue;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.eclipse.digitaltwin.aas4j.v3.model.AasSubmodelElements;
import org.eclipse.digitaltwin.aas4j.v3.model.DataTypeDefXsd;
import org.eclipse.digitaltwin.aas4j.v3.model.KeyTypes;
import org.eclipse.digitaltwin.aas4j.v3.model.OperationVariable;
import org.eclipse.digitaltwin.aas4j.v3.model.Property;
import org.eclipse.digitaltwin.aas4j.v3.model.ReferenceTypes;
import org.eclipse.digitaltwin.aas4j.v3.model.Submodel;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElementCollection;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElementList;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultKey;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultProperty;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultQualifier;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultReference;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultSubmodel;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultSubmodelElementCollection;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultSubmodelElementList;
import org.junit.jupiter.api.Test;


public class AasExpressionTest {

    private final Map<String, SubmodelElement> lastServiceArguments = new HashMap<>();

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


    private static SubmodelElementCollection collection(String idShort, SubmodelElement... elements) {
        return new DefaultSubmodelElementCollection.Builder()
                .idShort(idShort)
                .value(List.of(elements))
                .build();
    }


    private static SubmodelElementList list(String idShort, SubmodelElement... elements) {
        return new DefaultSubmodelElementList.Builder()
                .idShort(idShort)
                .orderRelevant(true)
                .typeValueListElement(AasSubmodelElements.PROPERTY)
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
        return new DPPContext(
                submodel("process", property("Temperature", DataTypeDefXsd.DOUBLE, "21.5"), property("Ok", DataTypeDefXsd.BOOLEAN, "true"),
                        property("Start", DataTypeDefXsd.DATE_TIME, "2026-07-30T11:17:18Z"),
                        property("OffsetStart", DataTypeDefXsd.DATE_TIME, "2026-07-30T13:17:18+02:00"),
                        property("Broken", DataTypeDefXsd.INT, "x")),
                submodel("batch",
                        collection("Info", property("Lot", "L-42"), property("in", "keyword"), property("MIN", DataTypeDefXsd.INT, "1")),
                        list("Items", property(null, DataTypeDefXsd.INT, "10"), property(null, DataTypeDefXsd.INT, "20"))),
                DPPHelper.asDPP(submodel("dpp", property("Temperature", DataTypeDefXsd.INT, "30"), computed("Computed", "1 + 2"),
                        computed("Generated", "ID()"), computed("Loop", "${dpp:Loop#value}"))));
    }


    private Object eval(TemplateContext templateContext, String source) throws Exception {
        EvaluationContext context = new EvaluationContextImpl(templateContext, new Service(ServiceConfigHelper.getDefaultServiceConfig()));
        context.registerService("weather", variables -> {
            lastServiceArguments.clear();
            lastServiceArguments.putAll(toMap(variables));
            return new SubmodelElementValue(
                    collection("Weather", property("Temperature", "12"), collection("Wind", property("Speed", DataTypeDefXsd.INT, "7"))));
        });
        context.registerService("answer", variables -> new NumberValue(41L));
        return new TemplatingEngine(context).evaluate(source).value();
    }


    private Object eval(String source) throws Exception {
        return eval(dppContext(), source);
    }


    private static Map<String, SubmodelElement> toMap(OperationVariable[] variables) {
        return Arrays.stream(variables)
                .map(OperationVariable::getValue)
                .collect(Collectors.toMap(SubmodelElement::getIdShort, element -> element));
    }


    private Map<String, String> lastPropertyValues() {
        return lastServiceArguments.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> ((Property) e.getValue()).getValue()));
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
        assertEquals(Map.of("city", "Berlin", "days", "3"), lastPropertyValues());
    }


    @Test
    public void testServiceCallNamedArgumentExpression() throws Exception {
        eval("${service:weather(days=1 + 2)}");
        assertEquals(Map.of("days", "3"), lastPropertyValues());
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
        for (String source: List.of("1 + 'a'", "!5", "-'a'", "'a' < 'b'", "1 & true", "5 ? 1 : 2", "MAX('a', 'b')", "INTEGRAL(1)", "YEAR(1)")) {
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
    public void testAttributeOfComputedElement() throws Exception {
        assertEquals("Computed", eval("${dpp:Computed#idShort}"));
    }


    @Test
    public void testCyclicExpression() {
        assertThrows(MalformedTemplateExpressionException.class, () -> eval("${dpp:Loop#value}"));
    }


    @Test
    public void testKeywordIdShorts() throws Exception {
        assertEquals("keyword", eval("${batch:Info.in#value}"));
        assertEquals(2L, eval("${batch:Info.MIN#value} + 1"));
    }


    @Test
    public void testMissingSubmodel() {
        TemplateContext noProcess = new TemplateContext(null, submodel("batch"));
        var e = assertThrows(MalformedTemplateExpressionException.class, () -> eval(noProcess, "${process:Temperature#value}"));
        assertEquals("No process submodel in this context", e.getMessage());
    }


    @Test
    public void testTypedServiceArguments() throws Exception {
        eval("${service:weather(days=3, ratio=0.5, ok=TRUE, at=2026-01-01T00:00:00Z, city='Berlin')}");
        Map<String, DataTypeDefXsd> types = lastServiceArguments.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> ((Property) e.getValue()).getValueType()));
        assertEquals(Map.of("days", DataTypeDefXsd.LONG, "ratio", DataTypeDefXsd.DOUBLE, "ok", DataTypeDefXsd.BOOLEAN, "at", DataTypeDefXsd.DATE_TIME,
                "city", DataTypeDefXsd.STRING), types);
        assertEquals("2026-01-01T00:00:00Z", lastPropertyValues().get("at"));
    }


    @Test
    public void testServiceElementArgument() throws Exception {
        TemplateContext context = dppContext();
        eval(context, "${service:weather(info=${batch:Info})}");
        var argument = assertInstanceOf(SubmodelElementCollection.class, lastServiceArguments.get("info"));
        assertEquals(3, argument.getValue().size());
        assertEquals("Info", context.getBatch().getSubmodelElements().getFirst().getIdShort());
    }


    @Test
    public void testServiceTimeSeriesArgument() throws Exception {
        eval("${service:weather(series=[(2026-01-01T00:00:00Z, 1), (2026-01-02T00:00:00Z, 2)])}");
        var argument = assertInstanceOf(SubmodelElementList.class, lastServiceArguments.get("series"));
        assertEquals(2, argument.getValue().size());
    }


    @Test
    public void testConcatRejectsElement() {
        assertThrows(MalformedTemplateExpressionException.class, () -> eval("CONCAT(${batch:Info})"));
    }


    @Test
    public void testShortCircuitSkipsReference() throws Exception {
        assertEquals(true, eval("true | ${process:Missing#value}"));
    }


    @Test
    public void testServiceCallPathOnPrimitiveRejected() {
        assertThrows(MalformedTemplateExpressionException.class, () -> eval("${service:answer():Temperature#value}"));
    }


    @Test
    public void testSubmodelElementListIndex() throws Exception {
        assertEquals(10L, eval("${batch:Items[0]#value}"));
        assertEquals(20L, eval("${batch:Items[1]#value}"));
    }


    @Test
    public void testTransitiveExpressionCachedAcrossBareAndValueReference() throws Exception {
        assertEquals(true, eval("${dpp:Generated} = ${dpp:Generated#value}"));
    }


    @Test
    public void testDateTimePropertyWithTimezoneOffset() throws Exception {
        assertEquals(11L, eval("HOURS(${process:OffsetStart#value})"));
    }


    @Test
    public void testServiceCallKeywordArgumentName() throws Exception {
        eval("${service:weather(in='Berlin', MIN=1)}");
        assertEquals(Map.of("in", "Berlin", "MIN", "1"), lastPropertyValues());
    }
}
