package eu.bi0space.aas.templating.parser.expression.function.aas;

import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.StringTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;
import org.eclipse.digitaltwin.aas4j.v3.model.DataTypeDefXsd;
import org.eclipse.digitaltwin.aas4j.v3.model.Property;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Optional;


public abstract class AASFunction extends UnconditionalFunction {

    protected TemplateConstant getAndCast(SubmodelElement submodelElement, String attributeName) {
        // Could also be done by serializing...
        if (attributeName.equals("value") && submodelElement instanceof Property property) {
            return cast(property.getValue(), property.getValueType());
        }
        Method[] methods = submodelElement.getClass().getMethods();
        for (Method method: methods) {
            if (method.getName().equals(attributeName)) {
                try {
                    return new StringTemplateConstant((String) method.invoke(this));
                }
                catch (IllegalAccessException | InvocationTargetException e) {
                    throw new RuntimeException("Halp");
                }
            }
        }
        throw new IllegalArgumentException(String.format("SubmodelElement %s does not have attribute %s", submodelElement.getIdShort(), attributeName));
    }


    private TemplateConstant cast(String value, DataTypeDefXsd valueType) {
        // TODO
        return new StringTemplateConstant(Optional.ofNullable(valueType).map(Enum::name).orElse("unknown")
                .concat("::")
                .concat(Optional.ofNullable(value).orElse("todo")));
    }
}
