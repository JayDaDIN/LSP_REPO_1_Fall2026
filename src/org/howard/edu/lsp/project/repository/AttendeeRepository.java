package org.howard.edu.lsp.project.repository;

import java.util.List;
import java.util.Optional;

import org.howard.edu.lsp.project.model.Attendee;

/**
 * Storage for {@link Attendee} objects. The services depend on this interface, not
 * on a particular storage technology.
 */
public interface AttendeeRepository {

    /**
     * Stores an attendee, replacing any stored attendee with the same identifier.
     *
     * @param attendee the attendee to store
     */
    void save(Attendee attendee);

    /**
     * Looks up an attendee by identifier.
     *
     * @param id the attendee id
     * @return the attendee, or an empty {@code Optional} if none exists
     */
    Optional<Attendee> findById(String id);

    /**
     * Reports whether an attendee with the given identifier is stored.
     *
     * @param id the attendee id
     * @return {@code true} if the attendee exists
     */
    boolean existsById(String id);

    /**
     * Returns every stored attendee in the order it was first saved.
     *
     * @return an unmodifiable list of attendees
     */
    List<Attendee> findAll();
}
