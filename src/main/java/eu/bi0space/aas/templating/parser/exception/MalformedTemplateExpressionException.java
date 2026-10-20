package eu.bi0space.aas.templating.parser.exception;

public class MalformedTemplateExpressionException extends IllegalArgumentException {
    public MalformedTemplateExpressionException(String message) {
        super(message);
    }


    public MalformedTemplateExpressionException(String message, Throwable cause) {
        super(message, cause);
    }


    public MalformedTemplateExpressionException(Throwable cause) {
        super(cause);
    }
}
