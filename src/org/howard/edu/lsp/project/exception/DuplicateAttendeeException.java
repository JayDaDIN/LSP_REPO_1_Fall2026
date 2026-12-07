package org.howard.edu.lsp.project.exception;

/**
 * Thrown when an attendee is created with an identifier that is already in use.
 */
public class DuplicateAttendeeException extends EventSystemException {

    /** Serialization version for this exception class. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates a new {@code DuplicateAttendeeException} with a descriptive message.
     *
     * @param message explanation of why the operation was rejected
     */
    public DuplicateAttendeeException(String message) {
        super(message);
    }
}
