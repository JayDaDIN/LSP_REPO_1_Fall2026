package org.howard.edu.lsp.project.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;

import org.howard.edu.lsp.project.exception.InvalidStatusTransitionException;
import org.howard.edu.lsp.project.model.Attendee;
import org.howard.edu.lsp.project.model.Event;
import org.howard.edu.lsp.project.model.Registration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the in-memory repository implementations.
 */
class InMemoryRepositoryTest {

    /** A fixed event date used by the tests. */
    private static final LocalDateTime DATE = LocalDateTime.of(2026, 12, 15, 18, 0);

    /** Stored events keyed by event id, in insertion order. */
    private InMemoryEventRepository events;
    /** Stored attendees keyed by attendee id, in insertion order. */
    private InMemoryAttendeeRepository attendees;
    /** Stored registrations keyed by registration id, in insertion order. */
    private InMemoryRegistrationRepository registrations;
    /** Sample event E1. */
    private Event e1;
    /** Sample event E2. */
    private Event e2;
    /** Sample attendee A1. */
    private Attendee a1;
    /** Sample attendee A2. */
    private Attendee a2;

    /**
     * Creates the test class; JUnit creates a new instance for each test.
     */
    InMemoryRepositoryTest() {
    }

    /**
     * Creates empty repositories and sample objects before each test.
     */
    @BeforeEach
    void setUp() {
        events = new InMemoryEventRepository();
        attendees = new InMemoryAttendeeRepository();
        registrations = new InMemoryRegistrationRepository();
        e1 = new Event("E1", "Concert", "Music", "Cramton", DATE, 10);
        e2 = new Event("E2", "Lecture", "Talk", "Founders Library", DATE, 10);
        a1 = new Attendee("A1", "Jordan", "Smith", "js@howard.edu");
        a2 = new Attendee("A2", "Taylor", "Jones", "tj@howard.edu");
    }

    /**
     * A saved event can be found by id and is reported as existing.
     */
    @Test
    @DisplayName("event repository saves and finds by id")
    void eventSaveAndFind() {
        assertFalse(events.existsById("E1"));
        assertTrue(events.findById("E1").isEmpty());

        events.save(e1);

        assertTrue(events.existsById("E1"));
        assertSame(e1, events.findById("E1").orElseThrow());
    }

    /**
     * findAll returns events in the order they were saved, as a read-only list.
     */
    @Test
    @DisplayName("event repository findAll keeps insertion order and is read-only")
    void eventFindAllOrderAndReadOnly() {
        events.save(e1);
        events.save(e2);

        List<Event> all = events.findAll();
        assertEquals(List.of(e1, e2), all);
        assertThrows(UnsupportedOperationException.class, () -> all.add(e1));
    }

    /**
     * A saved attendee can be found by id, and findAll returns attendees in order.
     */
    @Test
    @DisplayName("attendee repository saves, finds, and lists")
    void attendeeSaveFindAndList() {
        assertTrue(attendees.findAll().isEmpty());
        attendees.save(a1);
        attendees.save(a2);

        assertTrue(attendees.existsById("A2"));
        assertFalse(attendees.existsById("A3"));
        assertSame(a1, attendees.findById("A1").orElseThrow());
        assertEquals(List.of(a1, a2), attendees.findAll());
    }

    /**
     * Registrations can be looked up by id, event, and attendee.
     */
    @Test
    @DisplayName("registration repository filters by event and attendee")
    void registrationQueries() {
        Registration r1 = new Registration("REG-1", a1, e1, DATE.minusDays(5));
        Registration r2 = new Registration("REG-2", a2, e1, DATE.minusDays(4));
        Registration r3 = new Registration("REG-3", a1, e2, DATE.minusDays(3));
        registrations.save(r1);
        registrations.save(r2);
        registrations.save(r3);

        assertEquals(3, registrations.count());
        assertSame(r2, registrations.findById("REG-2").orElseThrow());
        assertTrue(registrations.findById("REG-9").isEmpty());
        assertEquals(List.of(r1, r2), registrations.findByEventId("E1"));
        assertEquals(List.of(r1, r3), registrations.findByAttendeeId("A1"));
        assertTrue(registrations.findByEventId("NONE").isEmpty());
    }

    /**
     * Only ACTIVE registrations count toward an event's seats in use.
     * @throws InvalidStatusTransitionException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("countActiveByEventId ignores canceled registrations")
    void countActiveIgnoresCanceled() throws InvalidStatusTransitionException {
        Registration r1 = new Registration("REG-1", a1, e1, DATE.minusDays(5));
        Registration r2 = new Registration("REG-2", a2, e1, DATE.minusDays(4));
        registrations.save(r1);
        registrations.save(r2);
        assertEquals(2, registrations.countActiveByEventId("E1"));

        r1.cancel();

        assertEquals(1, registrations.countActiveByEventId("E1"));
        assertEquals(0, registrations.countActiveByEventId("E2"));
        assertEquals(2, registrations.count());
    }
}
