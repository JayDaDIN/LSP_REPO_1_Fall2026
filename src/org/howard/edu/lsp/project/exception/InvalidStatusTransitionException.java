package org.howard.edu.lsp.project.exception;

/**
 * Thrown when a status change is not valid from the object's current status,
 * such as closing a canceled event or canceling an already canceled registration.
 */
public class InvalidStatusTransitionException extends EventSystemException {

    /** Serialization version for this exception class. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates a new {@code InvalidStatusTransitionException} with a descriptive message.
     *
     * @param message explanation of why the operation was rejected
     */
    public InvalidStatusTransitionException(String message) {
        super(message);
    }
}
