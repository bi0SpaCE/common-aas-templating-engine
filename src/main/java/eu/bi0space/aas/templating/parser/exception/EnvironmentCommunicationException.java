package eu.bi0space.aas.templating.parser.exception;

/**
 * Communication with environment failed. This could be an operation returning "failed".
 */
public class EnvironmentCommunicationException extends TemplatingEngineException {

    public EnvironmentCommunicationException(String message, Throwable t) {
        super(message, t);
    }
}
