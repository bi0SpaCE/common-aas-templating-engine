package eu.bi0space.aas.templating.parser.expression.value;

import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;


public record IdShortPathTemplateConstant(IdShortPath value) implements TemplateConstant {
    @Override
    public boolean isIdShortPath() {
        return true;
    }


    @Override
    public IdShortPathTemplateConstant asIdShortPathConstant() {
        return this;
    }
}
