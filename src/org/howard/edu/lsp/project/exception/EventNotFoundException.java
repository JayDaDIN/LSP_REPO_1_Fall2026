package org.howard.edu.lsp.project.exception;

/**
 * Thrown when an operation refers to an event identifier that does not exist.
 */
public class EventNotFoundException extends EventSystemException {

    /** Serialization version for this exception class. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates a new {@code EventNotFoundException} with a descriptive message.
     *
     * @param message explanation of why the operation was rejected
     */
    public EventNotFoundException(String message) {
        super(message);
    }
}
