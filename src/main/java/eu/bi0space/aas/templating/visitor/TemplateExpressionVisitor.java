package eu.bi0space.aas.templating.visitor;

import eu.bi0space.aas.templating.parser.expression.TemplateExpression;
import eu.bi0space.aas.templating.parser.expression.function.NamedArgumentFunction;
import eu.bi0space.aas.templating.parser.expression.function.TernaryFunction;
import eu.bi0space.aas.templating.parser.expression.function.aas.AASReferenceFunction;
import eu.bi0space.aas.templating.parser.expression.function.aas.AASServiceCall;
import eu.bi0space.aas.templating.parser.expression.function.aggregate.Avg;
import eu.bi0space.aas.templating.parser.expression.function.aggregate.Concat;
import eu.bi0space.aas.templating.parser.expression.function.aggregate.Integral;
import eu.bi0space.aas.templating.parser.expression.function.aggregate.Max;
import eu.bi0space.aas.templating.parser.expression.function.aggregate.Min;
import eu.bi0space.aas.templating.parser.expression.function.arithmetic.Add;
import eu.bi0space.aas.templating.parser.expression.function.arithmetic.Divide;
import eu.bi0space.aas.templating.parser.expression.function.arithmetic.Modulo;
import eu.bi0space.aas.templating.parser.expression.function.arithmetic.Multiply;
import eu.bi0space.aas.templating.parser.expression.function.arithmetic.Subtract;
import eu.bi0space.aas.templating.parser.expression.function.combiner.AttributePathCombiner;
import eu.bi0space.aas.templating.parser.expression.function.combiner.IdShortPathCombiner;
import eu.bi0space.aas.templating.parser.expression.function.combiner.TimeSeriesCombiner;
import eu.bi0space.aas.templating.parser.expression.function.comparison.Equal;
import eu.bi0space.aas.templating.parser.expression.function.comparison.GreaterThan;
import eu.bi0space.aas.templating.parser.expression.function.comparison.GreaterThanEqual;
import eu.bi0space.aas.templating.parser.expression.function.comparison.LessThan;
import eu.bi0space.aas.templating.parser.expression.function.comparison.LessThanEqual;
import eu.bi0space.aas.templating.parser.expression.function.datetime.Day;
import eu.bi0space.aas.templating.parser.expression.function.datetime.Hours;
import eu.bi0space.aas.templating.parser.expression.function.datetime.Minutes;
import eu.bi0space.aas.templating.parser.expression.function.datetime.Month;
import eu.bi0space.aas.templating.parser.expression.function.datetime.Seconds;
import eu.bi0space.aas.templating.parser.expression.function.datetime.Year;
import eu.bi0space.aas.templating.parser.expression.function.logical.And;
import eu.bi0space.aas.templating.parser.expression.function.logical.Or;
import eu.bi0space.aas.templating.parser.expression.function.nullary.Id;
import eu.bi0space.aas.templating.parser.expression.function.nullary.Now;
import eu.bi0space.aas.templating.parser.expression.function.unary.NegateBoolean;
import eu.bi0space.aas.templating.parser.expression.function.unary.NegateNumber;
import eu.bi0space.aas.templating.parser.expression.value.BooleanValue;
import eu.bi0space.aas.templating.parser.expression.value.DateTimeValue;
import eu.bi0space.aas.templating.parser.expression.value.NumberValue;
import eu.bi0space.aas.templating.parser.expression.value.StringValue;
import eu.bi0space.aas.templating.parser.expression.value.TimeSeriesValue;
import eu.bi0space.aas.templating.parser.expression.value.aas.AasContext;
import eu.bi0space.aas.templating.parser.expression.value.aas.AttributePathValue;
import eu.bi0space.aas.templating.parser.expression.value.aas.IdShortPathValue;
import eu.bi0space.aas.templating.parser.expression.value.aas.NamedArgumentValue;
import eu.bi0space.aas.templating.parser.expression.value.aas.SubmodelElementValue;


public class TemplateExpressionVisitor {

    public void visit(TemplateExpression expr) {

    }


    public void visit(AASReferenceFunction expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(AASServiceCall expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(AasContext expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(Add expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(And expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(AttributePathCombiner expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(AttributePathValue expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(Avg expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(BooleanValue expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(Concat expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(DateTimeValue expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(Day expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(Divide expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(Equal expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(GreaterThan expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(GreaterThanEqual expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(Hours expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(Id expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(IdShortPathCombiner expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(IdShortPathValue expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(Integral expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(LessThan expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(LessThanEqual expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(Max expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(Min expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(Minutes expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(Modulo expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(Month expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(Multiply expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(NamedArgumentFunction expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(NamedArgumentValue expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(NegateBoolean expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(NegateNumber expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(Now expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(NumberValue expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(Or expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(Seconds expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(StringValue expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(SubmodelElementValue expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(Subtract expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(TernaryFunction expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(TimeSeriesCombiner expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(TimeSeriesValue expr) {
        visit((TemplateExpression) expr);
    }


    public void visit(Year expr) {
        visit((TemplateExpression) expr);
    }
}
