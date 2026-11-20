package eu.bi0space.aas.templating.visitor;

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.model.expression.TemplateExpression;
import eu.bi0space.aas.templating.model.expression.function.Function;
import eu.bi0space.aas.templating.model.expression.function.NamedArgumentFunction;
import eu.bi0space.aas.templating.model.expression.function.TernaryFunction;
import eu.bi0space.aas.templating.model.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.model.expression.value.Value;
import eu.bi0space.aas.templating.model.expression.value.internal.aas.NamedArgumentValue;


/**
 * Walks a {@link TemplateExpression} tree depth-first, recursing into the parameters of every {@link Function} and into the constant of a {@link NamedArgumentValue} automatically.
 *
 * <p>Unlike {@link TemplateExpressionEvaluator}, this class contains no evaluation logic; it only traverses. Implementations override the {@code visit} hooks for the node categories they care about:
 * {@link #visit(TemplateExpression)} is invoked for every node before its children, {@link #visit(Value)} for every leaf value. The results of visited children can be folded into the result of
 * their parent by overriding {@link #combineResults(Object, Object)}.
 *
 * @param <T> the result type of the visit.
 */
public abstract class TemplateExpressionWalker<T> implements TemplateExpressionVisitor<T> {

    /**
     * Entry point of a traversal. Equivalent to {@link TemplateExpression#accept}.
     *
     * @param expr the {@link TemplateExpression} to walk.
     * @return the aggregated result of the traversal.
     * @throws EnvironmentCommunicationException inherited from {@link TemplateExpression#accept}
     */
    public final T walk(TemplateExpression expr) throws EnvironmentCommunicationException {
        return expr.accept(this);
    }


    /**
     * The result returned for visited nodes whose {@code visit} hook is not overridden.
     *
     * @return the default visit result.
     */
    protected T defaultResult() {
        return null;
    }


    /**
     * Combines the result of a node with the result of one of its children.
     *
     * <p>By default, the results of children are discarded and the result of the parent node is returned.
     *
     * @param parentResult the result of the parent node.
     * @param childResult the result of the child node.
     * @return the combined result.
     */
    protected T combineResults(T parentResult, T childResult) {
        return parentResult;
    }


    @Override
    public T visit(TemplateExpression expr) throws EnvironmentCommunicationException {
        return defaultResult();
    }


    @Override
    public T visit(Value expr) throws EnvironmentCommunicationException {
        return visit((TemplateExpression) expr);
    }


    @Override
    public T visit(UnconditionalFunction expr) throws EnvironmentCommunicationException {
        return visitChildren(expr, visit((TemplateExpression) expr));
    }


    @Override
    public T visit(TernaryFunction expr) throws EnvironmentCommunicationException {
        return visitChildren(expr, visit((TemplateExpression) expr));
    }


    @Override
    public T visit(NamedArgumentFunction expr) throws EnvironmentCommunicationException {
        return visitChildren(expr, visit((TemplateExpression) expr));
    }


    @Override
    public T visit(NamedArgumentValue expr) throws EnvironmentCommunicationException {
        T result = visit((Value) expr);
        return combineResults(result, expr.constant().accept(this));
    }


    private T visitChildren(Function expr, T parentResult) throws EnvironmentCommunicationException {
        T result = parentResult;
        for (TemplateExpression parameter : expr.getParameters()) {
            result = combineResults(result, parameter.accept(this));
        }
        return result;
    }
}
