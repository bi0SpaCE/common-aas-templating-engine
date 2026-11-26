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

import eu.bi0space.aas.templating.exception.EnvironmentCommunicationException;
import eu.bi0space.aas.templating.model.expression.TemplateExpression;
import eu.bi0space.aas.templating.model.expression.function.NamedArgumentFunction;
import eu.bi0space.aas.templating.model.expression.function.TernaryFunction;
import eu.bi0space.aas.templating.model.expression.function.UnconditionalFunction;
import eu.bi0space.aas.templating.model.expression.function.aas.AASReferenceFunction;
import eu.bi0space.aas.templating.model.expression.function.aas.AASServiceCall;
import eu.bi0space.aas.templating.model.expression.function.aggregate.Avg;
import eu.bi0space.aas.templating.model.expression.function.aggregate.Concat;
import eu.bi0space.aas.templating.model.expression.function.aggregate.Integral;
import eu.bi0space.aas.templating.model.expression.function.aggregate.Max;
import eu.bi0space.aas.templating.model.expression.function.aggregate.Min;
import eu.bi0space.aas.templating.model.expression.function.arithmetic.Add;
import eu.bi0space.aas.templating.model.expression.function.arithmetic.Divide;
import eu.bi0space.aas.templating.model.expression.function.arithmetic.Modulo;
import eu.bi0space.aas.templating.model.expression.function.arithmetic.Multiply;
import eu.bi0space.aas.templating.model.expression.function.arithmetic.Subtract;
import eu.bi0space.aas.templating.model.expression.function.comparison.Equal;
import eu.bi0space.aas.templating.model.expression.function.comparison.GreaterThan;
import eu.bi0space.aas.templating.model.expression.function.comparison.GreaterThanEqual;
import eu.bi0space.aas.templating.model.expression.function.comparison.LessThan;
import eu.bi0space.aas.templating.model.expression.function.comparison.LessThanEqual;
import eu.bi0space.aas.templating.model.expression.function.datetime.Day;
import eu.bi0space.aas.templating.model.expression.function.datetime.Hours;
import eu.bi0space.aas.templating.model.expression.function.datetime.Minutes;
import eu.bi0space.aas.templating.model.expression.function.datetime.Month;
import eu.bi0space.aas.templating.model.expression.function.datetime.Seconds;
import eu.bi0space.aas.templating.model.expression.function.datetime.Year;
import eu.bi0space.aas.templating.model.expression.function.logical.And;
import eu.bi0space.aas.templating.model.expression.function.logical.Or;
import eu.bi0space.aas.templating.model.expression.function.nullary.Id;
import eu.bi0space.aas.templating.model.expression.function.nullary.Now;
import eu.bi0space.aas.templating.model.expression.function.unary.NegateBoolean;
import eu.bi0space.aas.templating.model.expression.function.unary.NegateNumber;
import eu.bi0space.aas.templating.model.expression.value.BooleanValue;
import eu.bi0space.aas.templating.model.expression.value.DateTimeValue;
import eu.bi0space.aas.templating.model.expression.value.NumberValue;
import eu.bi0space.aas.templating.model.expression.value.StringValue;
import eu.bi0space.aas.templating.model.expression.value.TimeSeriesValue;
import eu.bi0space.aas.templating.model.expression.value.Value;
import eu.bi0space.aas.templating.model.expression.value.aas.SubmodelElementValue;
import eu.bi0space.aas.templating.model.expression.value.internal.aas.AasContext;
import eu.bi0space.aas.templating.model.expression.value.internal.aas.AttributePathValue;
import eu.bi0space.aas.templating.model.expression.value.internal.aas.IdShortPathValue;
import eu.bi0space.aas.templating.model.expression.value.internal.aas.NamedArgumentValue;
import eu.bi0space.aas.templating.parser.combiner.AttributePathCombiner;
import eu.bi0space.aas.templating.parser.combiner.IdShortPathCombiner;
import eu.bi0space.aas.templating.parser.combiner.TimeSeriesCombiner;


/**
 * Visitor for {@link TemplateExpression} trees.
 *
 * <p>The concrete {@code visit} methods default to dispatching to the closest matching supertype so that
 * implementations only need to override the categories they care about.
 *
 * @param <T> the result type of the visit.
 */
public interface TemplateExpressionVisitor<T> {

    T visit(TemplateExpression expr) throws EnvironmentCommunicationException;


    default T visit(UnconditionalFunction expr) throws EnvironmentCommunicationException {
        return visit((TemplateExpression) expr);
    }


    default T visit(Value expr) throws EnvironmentCommunicationException {
        return visit((TemplateExpression) expr);
    }


    default T visit(AASReferenceFunction expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(AASServiceCall expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(AasContext expr) throws EnvironmentCommunicationException {
        return visit((Value) expr);
    }


    default T visit(Add expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(And expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(AttributePathCombiner expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(AttributePathValue expr) throws EnvironmentCommunicationException {
        return visit((Value) expr);
    }


    default T visit(Avg expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(BooleanValue expr) throws EnvironmentCommunicationException {
        return visit((Value) expr);
    }


    default T visit(Concat expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(DateTimeValue expr) throws EnvironmentCommunicationException {
        return visit((Value) expr);
    }


    default T visit(Day expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(Divide expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(Equal expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(GreaterThan expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(GreaterThanEqual expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(Hours expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(Id expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(IdShortPathCombiner expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(IdShortPathValue expr) throws EnvironmentCommunicationException {
        return visit((Value) expr);
    }


    default T visit(Integral expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(LessThan expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(LessThanEqual expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(Max expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(Min expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(Minutes expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(Modulo expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(Month expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(Multiply expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(NamedArgumentFunction expr) throws EnvironmentCommunicationException {
        return visit((TemplateExpression) expr);
    }


    default T visit(NamedArgumentValue expr) throws EnvironmentCommunicationException {
        return visit((Value) expr);
    }


    default T visit(NegateBoolean expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(NegateNumber expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(Now expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(NumberValue expr) throws EnvironmentCommunicationException {
        return visit((Value) expr);
    }


    default T visit(Or expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(Seconds expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(StringValue expr) throws EnvironmentCommunicationException {
        return visit((Value) expr);
    }


    default T visit(SubmodelElementValue expr) throws EnvironmentCommunicationException {
        return visit((Value) expr);
    }


    default T visit(Subtract expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(TernaryFunction expr) throws EnvironmentCommunicationException {
        return visit((TemplateExpression) expr);
    }


    default T visit(TimeSeriesCombiner expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }


    default T visit(TimeSeriesValue expr) throws EnvironmentCommunicationException {
        return visit((Value) expr);
    }


    default T visit(Year expr) throws EnvironmentCommunicationException {
        return visit((UnconditionalFunction) expr);
    }
}
