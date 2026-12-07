package org.howard.edu.lsp.project.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.howard.edu.lsp.project.model.Event;

/**
 * An {@link EventRepository} that keeps events in memory, keyed by event id.
 */
public class InMemoryEventRepository implements EventRepository {

    /** Stored events keyed by event id, in insertion order. */
    private final Map<String, Event> events = new LinkedHashMap<>();

    /**
     * Creates an empty in-memory repository.
     */
    public InMemoryEventRepository() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void save(Event event) {
        events.put(event.getId(), event);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Event> findById(String id) {
        return Optional.ofNullable(events.get(id));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean existsById(String id) {
        return events.containsKey(id);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Event> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(events.values()));
    }
}
