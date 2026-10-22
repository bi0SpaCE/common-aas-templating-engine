package eu.bi0space.aas.templating.exception;

/**
 * Access out of scope was attempted. For example, during creation of a batch DT, the DPP context was attempted to be referenced.
 */
public class OutOfScopeException extends TemplatingEngineException {
    public OutOfScopeException(String message) {
        super(message);
    }


    public OutOfScopeException(String message, Throwable cause) {
        super(message, cause);
    }
}
