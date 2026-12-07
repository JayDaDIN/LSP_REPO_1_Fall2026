package org.howard.edu.lsp.project.model;

/**
 * The status of a {@link Registration}.
 */
public enum RegistrationStatus {
    /** The registration is in effect and occupies one seat of the event's capacity. */
    ACTIVE,
    /** The registration was canceled and no longer occupies a seat. */
    CANCELED
}
