package eu.bi0space.aas.templating.parser.expression.function.aggregate;

import eu.bi0space.aas.templating.parser.expression.EvaluationContext;
import eu.bi0space.aas.templating.parser.expression.value.TemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.StringTemplateConstant;
import eu.bi0space.aas.templating.parser.expression.value.Value;

import java.util.List;


public class Concat extends AggregateFunction {

    @Override
    protected boolean validate(List<TemplateConstant> parameters) {
        TemplateConstant first = parameters.get(0);
        // TODO support more types if needed
        return first.isString();
    }


    @Override
    protected TemplateConstant eval(EvaluationContext context, List<TemplateConstant> parameters) {
        return new StringTemplateConstant(parameters.stream().map(Value::asStringConstant).map(StringTemplateConstant::value).reduce("", String::concat));
    }
}
