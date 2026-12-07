package org.howard.edu.lsp.project.model;

import java.time.LocalDateTime;
import java.util.Objects;

import org.howard.edu.lsp.project.exception.InvalidStatusTransitionException;

/**
 * A university-sponsored activity that attendees may register for. A new event
 * starts {@link EventStatus#OPEN}. It can be closed (no more registrations) or
 * canceled. Rules that need information beyond a single event, such as the
 * current date and the number of active registrations, are enforced by the
 * service layer.
 */
public class Event {

    /** Unique identifier; never changes after construction. */
    private final String id;
    /** The event name. */
    private String name;
    /** The event description. */
    private String description;
    /** Where the event takes place. */
    private String location;
    /** The date and time the event starts. */
    private LocalDateTime dateTime;
    /** The maximum number of attendees with active registrations. */
    private int maxCapacity;
    /** The current lifecycle status. */
    private EventStatus status;

    /**
     * Creates a new event with status {@link EventStatus#OPEN}.
     *
     * @param id unique event identifier
     * @param name event name
     * @param description event description
     * @param location where the event takes place
     * @param dateTime the date and time the event starts
     * @param maxCapacity the maximum number of attendees; must be at least 1
     * @throws IllegalArgumentException if any value is null or blank, or the capacity is less than 1
     */
    public Event(String id, String name, String description, String location,
                 LocalDateTime dateTime, int maxCapacity) {
        this.id = Validation.requireText(id, "Event id");
        applyDetails(name, description, location, dateTime, maxCapacity);
        this.status = EventStatus.OPEN;
    }

    /**
     * Replaces the editable details of this event. The identifier and status are
     * not changed. All values are validated before any field is changed, so a
     * failed call leaves the event unchanged.
     *
     * @param newName the new event name
     * @param newDescription the new description
     * @param newLocation the new location
     * @param newDateTime the new date and time
     * @param newMaxCapacity the new maximum capacity; must be at least 1
     * @throws IllegalArgumentException if any value is null or blank, or the capacity is less than 1
     */
    public void updateDetails(String newName, String newDescription, String newLocation,
                              LocalDateTime newDateTime, int newMaxCapacity) {
        applyDetails(newName, newDescription, newLocation, newDateTime, newMaxCapacity);
    }

    /**
     * Validates and stores the editable details. Shared by the constructor and
     * {@link #updateDetails}; private so subclasses cannot change how a new event
     * is initialized.
     *
     * @param newName the new event name
     * @param newDescription the new description
     * @param newLocation the new location
     * @param newDateTime the new date and time
     * @param newMaxCapacity the new maximum capacity; must be at least 1
     * @throws IllegalArgumentException if any value is null or blank, or the capacity is less than 1
     */
    private void applyDetails(String newName, String newDescription, String newLocation,
                              LocalDateTime newDateTime, int newMaxCapacity) {
        String validName = Validation.requireText(newName, "Event name");
        String validDescription = Validation.requireText(newDescription, "Event description");
        String validLocation = Validation.requireText(newLocation, "Event location");
        LocalDateTime validDateTime = Validation.requireNonNull(newDateTime, "Event date and time");
        validateCapacity(newMaxCapacity);

        this.name = validName;
        this.description = validDescription;
        this.location = validLocation;
        this.dateTime = validDateTime;
        this.maxCapacity = newMaxCapacity;
    }

    /**
     * Checks that a capacity value is positive.
     *
     * @param capacity the capacity to check
     * @throws IllegalArgumentException if the capacity is less than 1
     */
    private static void validateCapacity(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Maximum capacity must be at least 1, was " + capacity);
        }
    }

    /**
     * Closes the event so it no longer accepts registrations.
     *
     * @throws InvalidStatusTransitionException if the event is not currently OPEN
     */
    public void close() throws InvalidStatusTransitionException {
        if (status != EventStatus.OPEN) {
            throw new InvalidStatusTransitionException(
                    "Event " + id + " cannot be closed because it is " + status);
        }
        status = EventStatus.CLOSED;
    }

    /**
     * Cancels the event. Both OPEN and CLOSED events may be canceled.
     *
     * @throws InvalidStatusTransitionException if the event is already CANCELED
     */
    public void cancel() throws InvalidStatusTransitionException {
        if (status == EventStatus.CANCELED) {
            throw new InvalidStatusTransitionException("Event " + id + " is already canceled");
        }
        status = EventStatus.CANCELED;
    }

    /**
     * Reports whether the event currently accepts registrations.
     *
     * @return {@code true} if the status is OPEN
     */
    public boolean isOpen() {
        return status == EventStatus.OPEN;
    }

    /**
     * Returns the unique event identifier.
     *
     * @return the event id
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the event name.
     *
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the event description.
     *
     * @return the description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the event location.
     *
     * @return the location
     */
    public String getLocation() {
        return location;
    }

    /**
     * Returns the date and time the event starts.
     *
     * @return the event date and time
     */
    public LocalDateTime getDateTime() {
        return dateTime;
    }

    /**
     * Returns the maximum number of attendees.
     *
     * @return the maximum capacity
     */
    public int getMaxCapacity() {
        return maxCapacity;
    }

    /**
     * Returns the current event status.
     *
     * @return the status
     */
    public EventStatus getStatus() {
        return status;
    }

    /**
     * Two events are equal when they have the same identifier.
     *
     * @param other the object to compare with
     * @return {@code true} if {@code other} is an event with the same id
     */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Event)) {
            return false;
        }
        return id.equals(((Event) other).id);
    }

    /**
     * Returns a hash code based on the event identifier.
     *
     * @return the hash code
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /**
     * Returns a readable description of the event.
     *
     * @return a string containing the id, name, date, capacity, and status
     */
    @Override
    public String toString() {
        return "Event[" + id + ", " + name + ", " + dateTime + ", capacity " + maxCapacity
                + ", " + status + "]";
    }
}
