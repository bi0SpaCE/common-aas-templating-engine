package eu.bi0space.aas.templating.parser.expression;

public interface Expression {
    public Value evaluate(EvaluationContext context);
}
