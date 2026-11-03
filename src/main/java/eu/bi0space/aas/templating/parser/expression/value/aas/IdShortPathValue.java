package eu.bi0space.aas.templating.parser.expression.value.aas;

import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;
import eu.bi0space.aas.templating.parser.Visitor;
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
    public void accept(Visitor v) {
        v.visit(this);
    }
}
