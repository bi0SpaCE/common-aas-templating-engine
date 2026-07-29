package eu.bi0space.aas.templating.parser.expression.value;

import java.util.List;
import java.util.Map;


public record ServiceCallTemplateConstant(String serviceIdentifier, Map<String, String> namedArgumentList, List<String> attributePath, String attributeName) implements
        TemplateConstant {
    @Override
    public boolean isServiceCall() {
        return true;
    }


    @Override
    public ServiceCallTemplateConstant asServiceCallConstant() {
        return this;
    }
}
