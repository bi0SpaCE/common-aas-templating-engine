package eu.bi0space.aas.templating.parser.expression.value;

import java.util.List;


public record AASReferenceTemplateConstant(String aasContext, List<String> idShortPath, String attributeName) implements TemplateConstant {
    @Override
    public boolean isAASReference() {
        return true;
    }


    @Override
    public AASReferenceTemplateConstant asAASReferenceConstant() {
        return this;
    }
}
