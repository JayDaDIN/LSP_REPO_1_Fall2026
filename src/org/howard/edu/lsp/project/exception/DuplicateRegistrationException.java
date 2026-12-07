package org.howard.edu.lsp.project.exception;

/**
 * Thrown when an attendee tries to register for an event they already hold an
 * active registration for.
 */
public class DuplicateRegistrationException extends EventSystemException {

    /** Serialization version for this exception class. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates a new {@code DuplicateRegistrationException} with a descriptive message.
     *
     * @param message explanation of why the operation was rejected
     */
    public DuplicateRegistrationException(String message) {
        super(message);
    }
}
