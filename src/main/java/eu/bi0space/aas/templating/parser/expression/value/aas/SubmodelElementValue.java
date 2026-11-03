package eu.bi0space.aas.templating.parser.expression.value.aas;

import eu.bi0space.aas.templating.parser.Visitor;
import eu.bi0space.aas.templating.parser.expression.value.Value;
import org.eclipse.digitaltwin.aas4j.v3.model.SubmodelElement;


public record SubmodelElementValue(SubmodelElement value) implements Value {

    @Override
    public void accept(Visitor v) {
        v.visit(this);
    }
}
