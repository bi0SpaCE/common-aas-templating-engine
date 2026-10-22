package eu.bi0space.aas.templating.exception;

/**
 * A given expression parsed correctly but was semantically wrong, e.g., calling a non-existent context.
 */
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
