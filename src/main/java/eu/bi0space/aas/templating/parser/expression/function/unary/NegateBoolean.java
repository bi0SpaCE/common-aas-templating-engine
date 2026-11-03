package eu.bi0space.aas.templating.parser.expression.function.unary;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import eu.bi0space.aas.templating.parser.expression.value.BooleanValue;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.List;


public class NegateBoolean extends UnaryFunction {

    @Override
    public void validate(List<Value> parameters) {
        super.validate(parameters);
        if (!parameters.get(0).isBoolean()) {
            doThrow(parameters);
        }
    }


    @Override
    public Value eval(EvaluationContext context, List<Value> parameters) {
        return new BooleanValue(!parameters.get(0).asBoolean());
    }


    @Override
    public <T> T accept(TemplateExpressionVisitor<T> v) throws EnvironmentCommunicationException {
        return v.visit(this);
    }
}
