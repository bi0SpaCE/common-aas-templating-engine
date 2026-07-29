package eu.bi0space.aas.templating.parser.expression.value;

import java.util.List;


public record AASReferenceConstant(String aasContext, List<String> idShortPath, String attributeName) implements Constant {
    @Override
    public boolean isAASReference() {
        return true;
    }


    @Override
    public AASReferenceConstant asAASReferenceConstant() {
        return this;
    }
}
