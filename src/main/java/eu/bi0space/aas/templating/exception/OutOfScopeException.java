package eu.bi0space.aas.templating.exception;

public class OutOfScopeException extends TemplatingEngineException {
    public OutOfScopeException(String message) {
        super(message);
    }


    public OutOfScopeException(String message, Throwable cause) {
        super(message, cause);
    }
}
