package eu.bi0space.aas.templating.parser.expression.function.unary;

import eu.bi0space.aas.templating.context.EvaluationContext;
import eu.bi0space.aas.templating.visitor.TemplateExpressionVisitor;
import eu.bi0space.aas.templating.parser.expression.value.BooleanValue;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.List;


public class NegateBoolean extends UnaryFunction {

    @Override
    protected void validate(List<Value> parameters) {
        super.validate(parameters);
        if (!parameters.get(0).isBoolean()) {
            doThrow(parameters);
        }
    }


    @Override
    protected Value eval(EvaluationContext context, List<Value> parameters) {
        return new BooleanValue(!parameters.get(0).asBoolean());
    }


    @Override
    public void accept(TemplateExpressionVisitor v) {
        v.visit(this);
    }
}
