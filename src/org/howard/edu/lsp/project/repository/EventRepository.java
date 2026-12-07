package org.howard.edu.lsp.project.repository;

import java.util.List;
import java.util.Optional;

import org.howard.edu.lsp.project.model.Event;

/**
 * Storage for {@link Event} objects. The services depend on this interface, not on
 * a particular storage technology, so the in-memory version used here could be
 * replaced by a database-backed version without changing any business logic.
 */
public interface EventRepository {

    /**
     * Stores an event, replacing any stored event with the same identifier.
     *
     * @param event the event to store
     */
    void save(Event event);

    /**
     * Looks up an event by identifier.
     *
     * @param id the event id
     * @return the event, or an empty {@code Optional} if none exists
     */
    Optional<Event> findById(String id);

    /**
     * Reports whether an event with the given identifier is stored.
     *
     * @param id the event id
     * @return {@code true} if the event exists
     */
    boolean existsById(String id);

    /**
     * Returns every stored event in the order it was first saved.
     *
     * @return an unmodifiable list of events
     */
    List<Event> findAll();
}
