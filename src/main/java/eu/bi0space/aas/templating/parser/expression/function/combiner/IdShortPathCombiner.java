package eu.bi0space.aas.templating.parser.expression.function.combiner;

import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;
import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import eu.bi0space.aas.templating.parser.expression.value.Value;
import eu.bi0space.aas.templating.parser.expression.value.aas.IdShortPathValue;

import java.util.List;


public class IdShortPathCombiner extends CombinerFunction {
    @Override
    protected void validate(List<Value> parameters) {
        if (!parameters.stream().allMatch(Value::isString)) {
            doThrow(parameters);
        }
    }


    @Override
    protected Value eval(EvaluationContext context, List<Value> parameters) {
        return new IdShortPathValue(
                IdShortPath.parse(parameters.stream()
                        .map(Value::asString)
                        .reduce("", (x, y) -> String.format("%s.%s", x, y))));
    }


    @Override
    public void accept(TemplateExpressionVisitor v) {
        v.visit(this);
    }
}
