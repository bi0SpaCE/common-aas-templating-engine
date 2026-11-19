package eu.bi0space.aas.templating.parser.expression.function.aas;

import eu.bi0space.aas.templating.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.OtherValue;
import eu.bi0space.aas.templating.parser.expression.value.Value;
import eu.bi0space.aas.templating.parser.expression.value.aas.SubmodelElementValue;
import org.eclipse.digitaltwin.aas4j.v3.model.Referable;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;

import javax.annotation.Nullable;


public abstract class AASFunction extends UnconditionalFunction {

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
