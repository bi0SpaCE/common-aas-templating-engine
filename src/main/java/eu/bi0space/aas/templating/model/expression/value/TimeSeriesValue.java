/*
 * Copyright (c) 2024 Fraunhofer IOSB, eine rechtlich nicht selbstaendige
 * Einrichtung der Fraunhofer-Gesellschaft zur Foerderung der angewandten
 * Forschung e.V.
 * 
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *     http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package eu.bi0space.aas.templating.model.expression.value;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.eclipse.digitaltwin.aas4j.v3.model.AasSubmodelElements;
import org.eclipse.digitaltwin.aas4j.v3.model.DataTypeDefXsd;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultProperty;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultSubmodelElementCollection;
import org.eclipse.digitaltwin.aas4j.v3.model.impl.DefaultSubmodelElementList;


public record TimeSeriesValue(Map<Instant, Double> value) implements Value {

    public TimeSeriesValue(Map.Entry<Instant, Double> value) {
        this(Map.ofEntries(value));
    }

    public TimeSeriesValue() {
        this(Map.of());
    }

    @Override
    public boolean isTimeSeries() {
        return true;
    }

    @Override
    public Map<Instant, Double> asTimeSeries() {
        return value;
    }

    @Override
    public boolean isSubmodelElement() {
        return true;
    }

    @Override
    public SubmodelElement asSubmodelElement() {
        var records = new ArrayList<SubmodelElement>(value.size());

        // A Map does not necessarily preserve chronological order.
        var entries = new ArrayList<>(value.entrySet());
        entries.sort(Map.Entry.comparingByKey());

        for (var entry: entries) {
            var timestamp = new DefaultProperty.Builder()
                    .idShort("Timestamp")
                    .valueType(DataTypeDefXsd.DATE_TIME)
                    .value(DateTimeFormatter.ISO_INSTANT.format(entry.getKey()))
                    .build();

            double sample = entry.getValue();

            // XML Schema uses INF / -INF rather than Infinity / -Infinity.
            String sampleText = Double.isInfinite(sample)
                    ? (sample > 0 ? "INF" : "-INF")
                    : Double.toString(sample);

            var measurement = new DefaultProperty.Builder()
                    .idShort("Value")
                    .valueType(DataTypeDefXsd.DOUBLE)
                    .value(sampleText)
                    .build();

            // Direct children of a SubmodelElementList must not have an idShort.
            var record = new DefaultSubmodelElementCollection.Builder()
                    .value(List.of(timestamp, measurement))
                    .build();

            records.add(record);
        }

        return new DefaultSubmodelElementList.Builder()
                .idShort("TimeSeries")
                .orderRelevant(true)
                .typeValueListElement(
                        AasSubmodelElements.SUBMODEL_ELEMENT_COLLECTION)
                .value(records)
                .build();
    }

    @Override
    public <V> V accept(TemplateExpressionVisitor<V> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
