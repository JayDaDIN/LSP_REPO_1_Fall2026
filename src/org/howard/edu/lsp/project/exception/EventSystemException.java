package org.howard.edu.lsp.project.exception;

/**
 * Base class for every checked exception thrown by the event management system.
 * Catching this type handles any invalid operation the system can report.
 */
public class EventSystemException extends Exception {

    /** Serialization version for this exception class. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates a new {@code EventSystemException} with a descriptive message.
     *
     * @param message explanation of why the operation was rejected
     */
    public EventSystemException(String message) {
        super(message);
    }
}
