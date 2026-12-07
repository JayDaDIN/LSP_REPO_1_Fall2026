package org.howard.edu.lsp.project.exception;

/**
 * Thrown when a registration would exceed an event's maximum attendee capacity.
 */
public class EventFullException extends EventSystemException {

    /** Serialization version for this exception class. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates a new {@code EventFullException} with a descriptive message.
     *
     * @param message explanation of why the operation was rejected
     */
    public EventFullException(String message) {
        super(message);
    }
}
