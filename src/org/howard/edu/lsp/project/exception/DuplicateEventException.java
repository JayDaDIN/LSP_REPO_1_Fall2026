package org.howard.edu.lsp.project.exception;

/**
 * Thrown when an event is created with an identifier that is already in use.
 */
public class DuplicateEventException extends EventSystemException {

    /** Serialization version for this exception class. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates a new {@code DuplicateEventException} with a descriptive message.
     *
     * @param message explanation of why the operation was rejected
     */
    public DuplicateEventException(String message) {
        super(message);
    }
}
