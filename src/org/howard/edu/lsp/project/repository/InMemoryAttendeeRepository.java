package org.howard.edu.lsp.project.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.howard.edu.lsp.project.model.Attendee;

/**
 * An {@link AttendeeRepository} that keeps attendees in memory, keyed by attendee id.
 */
public class InMemoryAttendeeRepository implements AttendeeRepository {

    /** Stored attendees keyed by attendee id, in insertion order. */
    private final Map<String, Attendee> attendees = new LinkedHashMap<>();

    /**
     * Creates an empty in-memory repository.
     */
    public InMemoryAttendeeRepository() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void save(Attendee attendee) {
        attendees.put(attendee.getId(), attendee);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Attendee> findById(String id) {
        return Optional.ofNullable(attendees.get(id));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean existsById(String id) {
        return attendees.containsKey(id);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Attendee> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(attendees.values()));
    }
}
