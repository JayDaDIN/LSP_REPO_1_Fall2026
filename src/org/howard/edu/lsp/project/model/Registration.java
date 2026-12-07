package org.howard.edu.lsp.project.model;

import java.time.LocalDateTime;
import java.util.Objects;

import org.howard.edu.lsp.project.exception.InvalidStatusTransitionException;

/**
 * Records one attendee's participation in one event. A registration starts
 * {@link RegistrationStatus#ACTIVE} and can be canceled once. A canceled
 * registration frees its seat in the event.
 */
public class Registration {

    /** Unique identifier; never changes after construction. */
    private final String id;
    /** The attendee who registered. */
    private final Attendee attendee;
    /** The event registered for. */
    private final Event event;
    /** When the registration was made. */
    private final LocalDateTime timestamp;
    /** Whether the registration is ACTIVE or CANCELED. */
    private RegistrationStatus status;

    /**
     * Creates a new ACTIVE registration.
     *
     * @param id unique registration identifier
     * @param attendee the attendee who is registering
     * @param event the event being registered for
     * @param timestamp when the registration was made
     * @throws IllegalArgumentException if any value is null, or the id is blank
     */
    public Registration(String id, Attendee attendee, Event event, LocalDateTime timestamp) {
        this.id = Validation.requireText(id, "Registration id");
        this.attendee = Validation.requireNonNull(attendee, "Attendee");
        this.event = Validation.requireNonNull(event, "Event");
        this.timestamp = Validation.requireNonNull(timestamp, "Registration timestamp");
        this.status = RegistrationStatus.ACTIVE;
    }

    /**
     * Cancels this registration.
     *
     * @throws InvalidStatusTransitionException if the registration is already canceled
     */
    public void cancel() throws InvalidStatusTransitionException {
        if (status == RegistrationStatus.CANCELED) {
            throw new InvalidStatusTransitionException("Registration " + id + " is already canceled");
        }
        status = RegistrationStatus.CANCELED;
    }

    /**
     * Reports whether this registration is in effect.
     *
     * @return {@code true} if the status is ACTIVE
     */
    public boolean isActive() {
        return status == RegistrationStatus.ACTIVE;
    }

    /**
     * Returns the unique registration identifier.
     *
     * @return the registration id
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the registered attendee.
     *
     * @return the attendee
     */
    public Attendee getAttendee() {
        return attendee;
    }

    /**
     * Returns the event registered for.
     *
     * @return the event
     */
    public Event getEvent() {
        return event;
    }

    /**
     * Returns when the registration was made.
     *
     * @return the registration timestamp
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * Returns the registration status.
     *
     * @return the status
     */
    public RegistrationStatus getStatus() {
        return status;
    }

    /**
     * Two registrations are equal when they have the same identifier.
     *
     * @param other the object to compare with
     * @return {@code true} if {@code other} is a registration with the same id
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Registration)) {
            return false;
        }
        return id.equals(((Registration) other).id);
    }

    /**
     * Returns a hash code based on the registration identifier.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /**
     * Returns a readable description of the registration.
     *
     * @return a string containing the ids involved, the timestamp, and the status
     */
    @Override
    public String toString() {
        return "Registration[" + id + ", attendee " + attendee.getId() + ", event " + event.getId()
                + ", " + timestamp + ", " + status + "]";
    }
}
