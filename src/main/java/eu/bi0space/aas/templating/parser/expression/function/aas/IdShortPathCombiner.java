package eu.bi0space.aas.templating.parser.expression.function.aas;

import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;
import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.parser.expression.value.IdShortPathTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.StringTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.List;


public class IdShortPathCombiner extends UnconditionalFunction {
    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        return parameters.stream().allMatch(Value::isString);
    }


    @Override
    protected TemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        return new IdShortPathTemplateConstant(
                IdShortPath.parse(parameters.stream()
                        .map(Value::asStringConstant)
                        .map(StringTemplateConstant::value)
                        .reduce("", (x, y) -> String.format("%s.%s", x, y))));
    }
}
