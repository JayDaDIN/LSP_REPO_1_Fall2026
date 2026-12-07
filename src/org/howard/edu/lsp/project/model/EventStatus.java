package org.howard.edu.lsp.project.model;

/**
 * The lifecycle status of an {@link Event}.
 */
public enum EventStatus {
    /** The event is accepting new registrations. */
    OPEN,
    /** The event no longer accepts registrations, but has not been canceled. */
    CLOSED,
    /** The event has been canceled and will not take place. */
    CANCELED
}
