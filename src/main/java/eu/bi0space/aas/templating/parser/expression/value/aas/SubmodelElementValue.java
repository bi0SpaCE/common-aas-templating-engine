package eu.bi0space.aas.templating.parser.expression.value.aas;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import eu.bi0space.aas.templating.parser.expression.value.Value;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;


public record SubmodelElementValue(SubmodelElement value) implements Value {

    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
