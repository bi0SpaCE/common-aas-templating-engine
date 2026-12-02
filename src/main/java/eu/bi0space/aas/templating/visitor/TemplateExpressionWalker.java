/*
 * Copyright (c) 2024 Fraunhofer IOSB, eine rechtlich nicht selbstaendige
 * Einrichtung der Fraunhofer-Gesellschaft zur Foerderung der angewandten
 * Forschung e.V.
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package eu.bi0space.aas.templating.visitor;

import eu.bi0space.aas.templating.model.expression.TemplateExpression;


/**
 * Walks a {@link TemplateExpression} tree depth-first, parent before children.
 *
 * <p>Unlike {@link TemplateExpressionEvaluator}, this class contains no evaluation logic; it only traverses.
 * Implementations override {@link #visit(TemplateExpression)}, which is invoked for every node, and can pattern match
 * on the node types they care about. The results of children can be folded into the result of their parent by
 * overriding {@link #combineResults(Object, Object)}.
 *
 * @param <T> the result type of the visit.
 */
public abstract class TemplateExpressionWalker<T> {

    /**
     * Entry point of a traversal.
     *
     * @param expr the {@link TemplateExpression} to walk.
     * @return the aggregated result of the traversal.
     */
    public final T walk(TemplateExpression expr) {
        T result = visit(expr);
        for (TemplateExpression child: expr.children()) {
            result = combineResults(result, walk(child));
        }
        return result;
    }


    /**
     * The result returned for visited nodes if {@link #visit(TemplateExpression)} is not overridden.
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


    /**
     * Visits a single node, before its children.
     *
     * @param expr the node
     * @return the result for this node
     */
    protected T visit(TemplateExpression expr) {
        return defaultResult();
    }
}
