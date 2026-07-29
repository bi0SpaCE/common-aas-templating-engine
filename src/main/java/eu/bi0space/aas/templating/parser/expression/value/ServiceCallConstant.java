package eu.bi0space.aas.templating.parser.expression.value;

import java.util.List;
import java.util.Map;


public record ServiceCallConstant(String serviceIdentifier, Map<String, String> namedArgumentList, List<String> attributePath, String attributeName) implements Constant {
    @Override
    public boolean isServiceCall() {
        return true;
    }


    @Override
    public ServiceCallConstant asServiceCallConstant() {
        return this;
    }
}
