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
package eu.bi0space.aas.templating.model.expression.function.aas;

import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.model.expression.TemplateExpression;
import eu.bi0space.aas.templating.model.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.model.expression.value.OtherValue;
import eu.bi0space.aas.templating.model.expression.value.Value;
import eu.bi0space.aas.templating.model.expression.value.aas.SubmodelElementValue;
import java.util.List;
import javax.annotation.Nullable;
import org.eclipse.digitaltwin.aas4j.v3.model.Referable;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;


public abstract class AASFunction extends UnconditionalFunction {

    protected AASFunction(List<? extends TemplateExpression> arguments) {
        super(arguments);
    }


    protected Value getAndCast(Referable referable, @Nullable String attributeName) {
        // Could also be done by serializing...
        if (attributeName == null && referable instanceof SubmodelElement submodelElement) {
            return new SubmodelElementValue(submodelElement);
        }
        Object fieldValue = invoke(referable, attributeName);

        return new OtherValue(fieldValue);
    }


    private Object invoke(Referable element, String fieldName) {
        try {
            // TODO ReflectionHelper.getField()
            return element.getClass().getField(fieldName).get(element);
        }
        catch (IllegalAccessException | NoSuchFieldException e) {
            throw new MalformedTemplateExpressionException(String.format("Could not get field %s from %s", fieldName, element.getIdShort()), e);
        }
    }
}
