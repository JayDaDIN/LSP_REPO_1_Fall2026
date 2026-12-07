package org.howard.edu.lsp.project.model;

/**
 * Shared argument checks used by the model classes. This class only holds static
 * helpers and cannot be instantiated.
 */
final class Validation {

    /**
     * Prevents instantiation of this utility class.
     */
    private Validation() {
    }

    /**
     * Ensures a text value is present and not blank.
     *
     * @param value the value to check
     * @param fieldName the field name used in the error message
     * @return the value with leading and trailing whitespace removed
     * @throws IllegalArgumentException if the value is {@code null} or blank
     */
    static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be null or blank");
        }
        return value.trim();
    }

    /**
     * Ensures an object reference is not {@code null}.
     *
     * @param <T> the type of the value
     * @param value the value to check
     * @param fieldName the field name used in the error message
     * @return the same value
     * @throws IllegalArgumentException if the value is {@code null}
     */
    static <T> T requireNonNull(T value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " must not be null");
        }
        return value;
    }
}
