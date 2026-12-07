package org.howard.edu.lsp.project.exception;

/**
 * Thrown when a registration is attempted for an event that is CLOSED or CANCELED.
 */
public class EventNotOpenException extends EventSystemException {

    /** Serialization version for this exception class. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates a new {@code EventNotOpenException} with a descriptive message.
     *
     * @param message explanation of why the operation was rejected
     */
    public EventNotOpenException(String message) {
        super(message);
    }
}
