package eu.bi0space.aas.templating.parser.expression.value.aas;

import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;


public record IdShortPathTemplateConstant(IdShortPath value) implements TemplateConstant {
    @Override
    public boolean isIdShortPath() {
        return true;
    }


    @Override
    public IdShortPath asIdShortPath() {
        return value;
    }
}
