package org.howard.edu.lsp.project.repository;

import java.util.List;
import java.util.Optional;

import org.howard.edu.lsp.project.model.Registration;

/**
 * Storage for {@link Registration} objects. Registrations are never deleted;
 * canceling one changes its status, so the history is kept.
 */
public interface RegistrationRepository {

    /**
     * Stores a registration, replacing any stored registration with the same identifier.
     *
     * @param registration the registration to store
     */
    void save(Registration registration);

    /**
     * Looks up a registration by identifier.
     *
     * @param id the registration id
     * @return the registration, or an empty {@code Optional} if none exists
     */
    Optional<Registration> findById(String id);

    /**
     * Returns every registration, active or canceled, for the given event.
     *
     * @param eventId the event id
     * @return an unmodifiable list of registrations in the order they were made
     */
    List<Registration> findByEventId(String eventId);

    /**
     * Returns every registration, active or canceled, made by the given attendee.
     *
     * @param attendeeId the attendee id
     * @return an unmodifiable list of registrations in the order they were made
     */
    List<Registration> findByAttendeeId(String attendeeId);

    /**
     * Returns the number of stored registrations, including canceled ones.
     *
     * @return the total registration count
     */
    int count();

    /**
     * Counts the ACTIVE registrations for an event, which is the number of seats in use.
     *
     * @param eventId the event id
     * @return the number of active registrations
     */
    default int countActiveByEventId(String eventId) {
        int active = 0;
        for (Registration registration : findByEventId(eventId)) {
            if (registration.isActive()) {
                active++;
            }
        }
        return active;
    }
}
