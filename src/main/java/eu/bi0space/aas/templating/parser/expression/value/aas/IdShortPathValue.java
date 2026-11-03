package eu.bi0space.aas.templating.parser.expression.value.aas;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import eu.bi0space.aas.templating.parser.expression.value.Value;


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
