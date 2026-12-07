package org.howard.edu.lsp.project.exception;

/**
 * Thrown when an operation refers to an attendee identifier that does not exist.
 */
public class AttendeeNotFoundException extends EventSystemException {

    /** Serialization version for this exception class. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates a new {@code AttendeeNotFoundException} with a descriptive message.
     *
     * @param message explanation of why the operation was rejected
     */
    public AttendeeNotFoundException(String message) {
        super(message);
    }
}
