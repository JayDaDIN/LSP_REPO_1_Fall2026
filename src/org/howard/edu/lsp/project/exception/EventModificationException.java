package org.howard.edu.lsp.project.exception;

/**
 * Thrown when an event update is not allowed, for example because the event date
 * has already passed or the new capacity is below the number of active registrations.
 */
public class EventModificationException extends EventSystemException {

    /** Serialization version for this exception class. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates a new {@code EventModificationException} with a descriptive message.
     *
     * @param message explanation of why the operation was rejected
     */
    public EventModificationException(String message) {
        super(message);
    }
}
