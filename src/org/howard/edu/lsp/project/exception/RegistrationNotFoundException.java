package org.howard.edu.lsp.project.exception;

/**
 * Thrown when an operation refers to a registration identifier that does not exist.
 */
public class RegistrationNotFoundException extends EventSystemException {

    /** Serialization version for this exception class. */
    private static final long serialVersionUID = 1L;

    /**
     * Creates a new {@code RegistrationNotFoundException} with a descriptive message.
     *
     * @param message explanation of why the operation was rejected
     */
    public RegistrationNotFoundException(String message) {
        super(message);
    }
}
