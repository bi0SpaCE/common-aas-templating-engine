package eu.bi0space.aas.templating.parser.expression.function.combiner;

import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;
import eu.bi0space.aas.templating.parser.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.aas.AttributePathTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;

import java.util.List;


public class AttributePathCombiner extends UnconditionalFunction {
    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        // IdShortPath AttributeName
        return !parameters.isEmpty() &&
                (parameters.get(0).isIdShortPath() || parameters.get(0).isString()) &&
                (parameters.size() == 1 || parameters.size() == 2 && parameters.get(1).isString());
    }


    @Override
    protected TemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        IdShortPath idShortPath = parameters.get(0).isIdShortPath() ?
                parameters.get(0).asIdShortPath()
                : IdShortPath.parse(parameters.get(0).asString());
        return new AttributePathTemplateConstant(idShortPath, parameters.size() > 1 ? parameters.get(1).asString() : null);
    }
}
