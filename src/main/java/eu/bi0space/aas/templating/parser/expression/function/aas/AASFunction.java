package eu.bi0space.aas.templating.parser.expression.function.aas;

import eu.bi0space.aas.templating.parser.exception.MalformedTemplateExpressionException;
import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.StringValue;
import eu.bi0space.aas.templating.parser.expression.value.Value;
import eu.bi0space.aas.templating.parser.expression.value.aas.SubmodelElementValue;
import org.eclipse.digitaltwin.aas4j.v3.model.DataTypeDefXsd;
import org.eclipse.digitaltwin.aas4j.v3.model.Property;
import org.eclipse.digitaltwin.aas4j.v3.model.Referable;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;

import java.util.Optional;
import javax.annotation.Nullable;


public abstract class AASFunction extends UnconditionalFunction {

    protected Value getAndCast(Referable referable, @Nullable String attributeName) {
        // Could also be done by serializing...
        if (attributeName == null && referable instanceof SubmodelElement submodelElement) {
            return new SubmodelElementValue(submodelElement);
        }
        Object fieldValue = invoke(referable, attributeName);

        if (referable instanceof Property property) {
            return cast(fieldValue, Optional.ofNullable(property.getValueType()).orElse(DataTypeDefXsd.STRING));
        }

        throw new MalformedTemplateExpressionException(String.format("SubmodelElement %s does not have attribute %s", referable.getIdShort(), attributeName));
    }


    private Value cast(Object value, DataTypeDefXsd valueType) {
        // TODO map an Object to Value somehow. The type can be any field any AAS Referable can offer, e.g., String, DataTypeDefXsd, OperationVariable, List<SubmodelElement>, ...
        return new StringValue(Optional.ofNullable(valueType)
                .map(Enum::name)
                .orElse("unknown").concat("::")
                .concat(Optional.ofNullable(value.toString())
                        .orElse("todo")));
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
