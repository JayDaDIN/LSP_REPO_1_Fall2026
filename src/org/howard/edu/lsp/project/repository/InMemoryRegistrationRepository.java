package org.howard.edu.lsp.project.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.howard.edu.lsp.project.model.Registration;

/**
 * A {@link RegistrationRepository} that keeps registrations in memory, keyed by
 * registration id.
 */
public class InMemoryRegistrationRepository implements RegistrationRepository {

    /** Stored registrations keyed by registration id, in insertion order. */
    private final Map<String, Registration> registrations = new LinkedHashMap<>();

    /**
     * Creates an empty in-memory repository.
     */
    public InMemoryRegistrationRepository() {
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void save(Registration registration) {
        registrations.put(registration.getId(), registration);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Registration> findById(String id) {
        return Optional.ofNullable(registrations.get(id));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Registration> findByEventId(String eventId) {
        List<Registration> matches = new ArrayList<>();
        for (Registration registration : registrations.values()) {
            if (registration.getEvent().getId().equals(eventId)) {
                matches.add(registration);
            }
        }
        return Collections.unmodifiableList(matches);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Registration> findByAttendeeId(String attendeeId) {
        List<Registration> matches = new ArrayList<>();
        for (Registration registration : registrations.values()) {
            if (registration.getAttendee().getId().equals(attendeeId)) {
                matches.add(registration);
            }
        }
        return Collections.unmodifiableList(matches);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int count() {
        return registrations.size();
    }
}
