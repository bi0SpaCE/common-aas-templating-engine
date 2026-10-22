package eu.bi0space.aas.templating.exception;

/**
 * Communication with environment (FA³ST persistence, operation, ...) failed.
 */
public class EnvironmentCommunicationException extends TemplatingEngineException {

    public EnvironmentCommunicationException(String message, Throwable t) {
        super(message, t);
    }
}
