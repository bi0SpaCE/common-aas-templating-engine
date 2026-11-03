package eu.bi0space.aas.templating.parser.expression.value.aas;

import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import javax.annotation.Nullable;


public record AttributePathValue(IdShortPath idShortPath, @Nullable String attributeName) implements Value {

    @Override
    public boolean isAttributePath() {
        return true;
    }


    @Override
    public AttributePathValue asAttributePathConstant() {
        return this;
    }


    @Override
    public void accept(TemplateExpressionVisitor v) {
        v.visit(this);
    }
}
