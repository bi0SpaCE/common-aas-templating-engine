package eu.bi0space.aas.templating.parser.expression.function.combiner;

import de.fraunhofer.iosb.ilt.faaast.service.model.IdShortPath;
import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import eu.bi0space.aas.templating.parser.expression.value.Value;
import eu.bi0space.aas.templating.parser.expression.value.aas.AttributePathValue;

import java.util.List;


public class AttributePathCombiner extends CombinerFunction {
    @Override
    protected void validate(List<Value> parameters) {
        // IdShortPath AttributeName
        if (parameters.isEmpty() ||
                (!parameters.get(0).isIdShortPath() && !parameters.get(0).isString()) ||
                (parameters.size() != 1 && (parameters.size() != 2 || !parameters.get(1).isString()))) {
            doThrow(parameters);
        }
    }


    @Override
    protected Value eval(EvaluationContext context, List<Value> parameters) {
        IdShortPath idShortPath = parameters.get(0).isIdShortPath() ?
                parameters.get(0).asIdShortPath()
                : IdShortPath.parse(parameters.get(0).asString());
        return new AttributePathValue(idShortPath, parameters.size() > 1 ? parameters.get(1).asString() : null);
    }


    @Override
    public void accept(TemplateExpressionVisitor v) {
        v.visit(this);
    }
}
