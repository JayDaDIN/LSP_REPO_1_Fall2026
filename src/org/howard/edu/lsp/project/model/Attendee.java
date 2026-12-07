package org.howard.edu.lsp.project.model;

import java.util.Objects;

/**
 * A person who is eligible to register for university events. Attendees are
 * immutable once created and are identified by their unique attendee identifier.
 */
public class Attendee {

    /** Unique identifier; never changes after construction. */
    private final String id;
    /** The attendee's first name. */
    private final String firstName;
    /** The attendee's last name. */
    private final String lastName;
    /** The attendee's email address. */
    private final String email;

    /**
     * Creates a new attendee.
     *
     * @param id unique attendee identifier
     * @param firstName the attendee's first name
     * @param lastName the attendee's last name
     * @param email the attendee's email address; must contain one {@code @} with text on both sides
     * @throws IllegalArgumentException if any value is null or blank, or the email is not well formed
     */
    public Attendee(String id, String firstName, String lastName, String email) {
        this.id = Validation.requireText(id, "Attendee id");
        this.firstName = Validation.requireText(firstName, "First name");
        this.lastName = Validation.requireText(lastName, "Last name");
        this.email = validateEmail(email);
    }

    /**
     * Checks that an email address is present and has the basic {@code name@domain} shape.
     *
     * @param email the email address to check
     * @return the trimmed email address
     * @throws IllegalArgumentException if the email is null, blank, or not well formed
     */
    private static String validateEmail(String email) {
        String trimmed = Validation.requireText(email, "Email");
        int at = trimmed.indexOf('@');
        if (at <= 0 || at != trimmed.lastIndexOf('@') || at == trimmed.length() - 1) {
            throw new IllegalArgumentException("Email is not a valid address: " + email);
        }
        return trimmed;
    }

    /**
     * Returns the unique attendee identifier.
     *
     * @return the attendee id
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the attendee's first name.
     *
     * @return the first name
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Returns the attendee's last name.
     *
     * @return the last name
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Returns the attendee's full name as "first last".
     *
     * @return the full name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Returns the attendee's email address.
     *
     * @return the email address
     */
    public String getEmail() {
        return email;
    }

    /**
     * Two attendees are equal when they have the same identifier.
     *
     * @param other the object to compare with
     * @return {@code true} if {@code other} is an attendee with the same id
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Attendee)) {
            return false;
        }
        return id.equals(((Attendee) other).id);
    }

    /**
     * Returns a hash code based on the attendee identifier.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /**
     * Returns a readable description of the attendee.
     *
     * @return a string containing the id, name, and email
     */
    @Override
    public String toString() {
        return "Attendee[" + id + ", " + getFullName() + ", " + email + "]";
    }
}
