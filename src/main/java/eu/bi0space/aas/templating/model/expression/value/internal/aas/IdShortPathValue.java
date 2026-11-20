package eu.bi0space.aas.templating.model.expression.value.internal.aas;

import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;
import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.model.expression.value.Value;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;


public record IdShortPathValue(IdShortPath value) implements Value {
    @Override
    public boolean isIdShortPath() {
        return true;
    }


    @Override
    public IdShortPath asIdShortPath() {
        return value;
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
