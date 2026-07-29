package eu.bi0space.aas.templating.parser.expression.function.aggregate;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.Constant;
import eu.bi0space.aas.templating.parser.expression.value.StringConstant;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.List;


public class Concat extends AggregateFunction {

    @Override
    protected boolean validate(List<Constant> parameters) {
        Constant first = parameters.getFirst();
        // TODO support more types if needed
        return first.isString();
    }


    @Override
    protected Constant eval(EvaluationContext context, List<Constant> parameters) {
        return new StringConstant(parameters.stream().map(Value::asStringConstant).map(StringConstant::value).reduce("", String::concat));
    }
}
