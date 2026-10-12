package eu.bi0space.aas.templating.parser.expression.function.aas;

import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.StringValue;
import eu.bi0space.aas.templating.parser.expression.value.Value;
import eu.bi0space.aas.templating.parser.expression.value.aas.SubmodelElementValue;
import org.eclipse.digitaltwin.aas4j.v3.model.DataTypeDefXsd;
import org.eclipse.digitaltwin.aas4j.v3.model.Property;
import org.eclipse.digitaltwin.aas4j.v3.model.Referable;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Optional;
import javax.annotation.Nullable;


public abstract class AASFunction extends UnconditionalFunction {

    protected Value getAndCast(Referable referable, @Nullable String attributeName) {
        // Could also be done by serializing...
        if (attributeName == null && referable instanceof SubmodelElement submodelElement) {
            return new SubmodelElementValue(submodelElement);
        }
        String retVal = invoke(referable, attributeName);

        if (referable instanceof Property property) {
            return cast(retVal, Optional.ofNullable(property.getValueType()).orElse(DataTypeDefXsd.STRING));
        }

        throw new IllegalArgumentException(String.format("SubmodelElement %s does not have attribute %s", referable.getIdShort(), attributeName));
    }


    private Value cast(String value, DataTypeDefXsd valueType) {
        // TODO can probably be done with FA³ST
        return new StringValue(Optional.ofNullable(valueType)
                .map(Enum::name)
                .orElse("unknown").concat("::")
                .concat(Optional.ofNullable(value)
                        .orElse("todo")));
    }


    private String invoke(Referable element, String methodName) {
        Method method = Arrays.stream(element.getClass().getMethods())
                .filter(m -> m.getName().equals(String.format("%s%c%s", "get", Character.toUpperCase(methodName.charAt(0)), methodName.substring(1))))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(String.format("Could not find field %s in SubmodelElement %s", methodName, element.getIdShort())));
        try {
            return (String) method.invoke(element);
        }
        catch (IllegalAccessException | InvocationTargetException e) {
            throw new IllegalArgumentException(String.format("Could not invoke getter for field %s in SubmodelElement %s", methodName, element.getIdShort()));
        }
    }
}
