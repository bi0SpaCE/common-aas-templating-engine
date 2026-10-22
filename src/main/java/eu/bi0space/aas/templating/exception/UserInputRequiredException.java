package eu.bi0space.aas.templating.exception;

import org.eclipse.digitaltwin.aas4j.v3.model.Reference;


/**
 * Thrown if a referenced element requires user input.
 */
public class UserInputRequiredException extends TemplatingEngineException {
    private final Reference reference;


    /**
     * Class constructor.
     *
     * @param reference Reference to the element that requires user input.
     * @param message Message of the exception.
     */
    public UserInputRequiredException(Reference reference, String message) {
        super(message);
        this.reference = reference;
    }


    public Reference getReference() {
        return reference;
    }
}
