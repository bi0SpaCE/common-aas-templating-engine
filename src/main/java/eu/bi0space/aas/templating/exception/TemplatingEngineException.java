package eu.bi0space.aas.templating.exception;

/**
 * Generic exception thrown by the templating engine.
 */
public class TemplatingEngineException extends Exception {
    public TemplatingEngineException(String message) {
        super(message);
    }


    public TemplatingEngineException(String message, Throwable cause) {
        super(message, cause);
    }
}
