package org.howard.edu.lsp.project.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import org.howard.edu.lsp.project.exception.DuplicateEventException;
import org.howard.edu.lsp.project.exception.EventModificationException;
import org.howard.edu.lsp.project.exception.EventNotFoundException;
import org.howard.edu.lsp.project.exception.EventSystemException;
import org.howard.edu.lsp.project.exception.InvalidStatusTransitionException;
import org.howard.edu.lsp.project.model.Event;
import org.howard.edu.lsp.project.model.EventStatus;
import org.howard.edu.lsp.project.repository.InMemoryAttendeeRepository;
import org.howard.edu.lsp.project.repository.InMemoryEventRepository;
import org.howard.edu.lsp.project.repository.InMemoryRegistrationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link EventService}: event creation, retrieval, update, close, and
 * cancel, including duplicate ids, the event-date rule, and the capacity rule.
 * A fixed clock set to 2026-12-01 12:00 UTC makes the date rule repeatable.
 */
class EventServiceTest {

    /** The fixed "current" time reported by the test clock. */
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 1, 12, 0);
    /** The scheduled start of the sample events. */
    private static final LocalDateTime EVENT_DATE = LocalDateTime.of(2026, 12, 15, 18, 0);

    /** Where events are stored. */
    private InMemoryEventRepository eventRepository;
    /** Where attendees are stored. */
    private InMemoryAttendeeRepository attendeeRepository;
    /** Where registrations are stored. */
    private InMemoryRegistrationRepository registrationRepository;
    /** The service under test, recreated before each test. */
    private EventService service;

    /**
     * Creates the test class; JUnit creates a new instance for each test.
     */
    EventServiceTest() {
    }

    /**
     * Creates a service with empty repositories and a clock fixed at {@link #NOW}.
     */
    @BeforeEach
    void setUp() {
        eventRepository = new InMemoryEventRepository();
        attendeeRepository = new InMemoryAttendeeRepository();
        registrationRepository = new InMemoryRegistrationRepository();
        service = new EventService(eventRepository, registrationRepository, clockAt(NOW));
    }

    /**
     * Builds a clock fixed at the given UTC date and time.
     *
     * @param dateTime the moment the clock should report
     * @return a fixed clock
     */
    private static Clock clockAt(LocalDateTime dateTime) {
        Instant instant = dateTime.toInstant(ZoneOffset.UTC);
        return Clock.fixed(instant, ZoneOffset.UTC);
    }

    /**
     * Creates the standard sample event used by many tests.
     *
     * @param capacity the maximum capacity
     * @return the created event
     * @throws DuplicateEventException never, because ids are unique within each test
     */
    private Event createSampleEvent(int capacity) throws DuplicateEventException {
        return service.createEvent("E1", "Homecoming Concert", "Annual concert",
                "Cramton Auditorium", EVENT_DATE, capacity);
    }

    /**
     * A created event is OPEN and can be retrieved by id.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("createEvent stores an OPEN event that getEvent returns")
    void createAndRetrieve() throws EventSystemException {
        Event created = createSampleEvent(100);

        assertEquals(EventStatus.OPEN, created.getStatus());
        assertSame(created, service.getEvent("E1"));
        assertEquals("Homecoming Concert", service.getEvent("E1").getName());
    }

    /**
     * A second event with an existing id is rejected and the original is kept.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("duplicate event id throws DuplicateEventException")
    void duplicateIdIsRejected() throws EventSystemException {
        createSampleEvent(100);

        assertThrows(DuplicateEventException.class, () -> service.createEvent("E1", "Other",
                "Other", "Other", EVENT_DATE, 5));
        assertEquals("Homecoming Concert", service.getEvent("E1").getName());
        assertEquals(1, service.getAllEvents().size());
    }

    /**
     * Invalid event data is rejected and nothing is stored.
     */
    @Test
    @DisplayName("invalid event data is rejected and not stored")
    void invalidDataIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createEvent("E1", "Name", "Desc", "Loc", EVENT_DATE, 0));
        assertThrows(IllegalArgumentException.class,
                () -> service.createEvent("E1", "", "Desc", "Loc", EVENT_DATE, 10));
        assertTrue(service.getAllEvents().isEmpty());
    }

    /**
     * Retrieving an unknown id throws EventNotFoundException.
     */
    @Test
    @DisplayName("unknown event id throws EventNotFoundException")
    void unknownIdThrows() {
        assertThrows(EventNotFoundException.class, () -> service.getEvent("NOPE"));
        assertThrows(EventNotFoundException.class, () -> service.getEvent(null));
    }

    /**
     * getAllEvents lists every event in creation order.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("getAllEvents lists events in creation order")
    void getAllEvents() throws EventSystemException {
        Event e1 = createSampleEvent(10);
        Event e2 = service.createEvent("E2", "Lecture", "Guest talk", "Founders Library", EVENT_DATE, 40);
        assertEquals(List.of(e1, e2), service.getAllEvents());
    }

    /**
     * An event can be updated before its date.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("updateEvent changes details before the event date")
    void updateBeforeEventDate() throws EventSystemException {
        createSampleEvent(100);
        LocalDateTime newDate = EVENT_DATE.plusDays(2);

        Event updated = service.updateEvent("E1", "Spring Concert", "Moved", "Burr Gym", newDate, 150);

        assertEquals("Spring Concert", updated.getName());
        assertEquals("Moved", updated.getDescription());
        assertEquals("Burr Gym", updated.getLocation());
        assertEquals(newDate, updated.getDateTime());
        assertEquals(150, updated.getMaxCapacity());
        assertEquals("Spring Concert", service.getEvent("E1").getName());
    }

    /**
     * An event cannot be updated once its date has passed.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("updateEvent after the event date throws EventModificationException")
    void updateAfterEventDateThrows() throws EventSystemException {
        createSampleEvent(100);
        EventService later = new EventService(eventRepository, registrationRepository,
                clockAt(EVENT_DATE.plusDays(1)));

        assertThrows(EventModificationException.class,
                () -> later.updateEvent("E1", "New", "New", "New", EVENT_DATE, 100));
        assertEquals("Homecoming Concert", service.getEvent("E1").getName());
    }

    /**
     * An event cannot be updated at the exact moment it starts (boundary).
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("updateEvent exactly at the event start throws (boundary)")
    void updateAtEventStartThrows() throws EventSystemException {
        createSampleEvent(100);
        EventService atStart = new EventService(eventRepository, registrationRepository, clockAt(EVENT_DATE));

        assertThrows(EventModificationException.class,
                () -> atStart.updateEvent("E1", "New", "New", "New", EVENT_DATE, 100));
    }

    /**
     * An event can still be updated one minute before it starts (boundary).
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("updateEvent one minute before the start succeeds (boundary)")
    void updateJustBeforeEventStartSucceeds() throws EventSystemException {
        createSampleEvent(100);
        EventService justBefore = new EventService(eventRepository, registrationRepository,
                clockAt(EVENT_DATE.minusMinutes(1)));

        Event updated = justBefore.updateEvent("E1", "New", "New", "New", EVENT_DATE, 100);
        assertEquals("New", updated.getName());
    }

    /**
     * Capacity cannot be lowered below the number of active registrations, but may
     * be lowered to exactly that number.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("updateEvent cannot lower capacity below active registrations")
    void updateCapacityBelowRegistrationsThrows() throws EventSystemException {
        createSampleEvent(5);
        AttendeeService attendees = new AttendeeService(attendeeRepository);
        RegistrationService registrations = new RegistrationService(
                eventRepository, attendeeRepository, registrationRepository, clockAt(NOW));
        attendees.createAttendee("A1", "Jordan", "Smith", "js@howard.edu");
        attendees.createAttendee("A2", "Taylor", "Jones", "tj@howard.edu");
        registrations.register("A1", "E1");
        registrations.register("A2", "E1");

        assertThrows(EventModificationException.class,
                () -> service.updateEvent("E1", "N", "D", "L", EVENT_DATE, 1));
        assertEquals(5, service.getEvent("E1").getMaxCapacity());

        Event updated = service.updateEvent("E1", "N", "D", "L", EVENT_DATE, 2);
        assertEquals(2, updated.getMaxCapacity());
    }

    /**
     * Updating an unknown event throws EventNotFoundException.
     */
    @Test
    @DisplayName("updateEvent on unknown id throws EventNotFoundException")
    void updateUnknownEventThrows() {
        assertThrows(EventNotFoundException.class,
                () -> service.updateEvent("NOPE", "N", "D", "L", EVENT_DATE, 10));
    }

    /**
     * Closing an OPEN event makes it CLOSED.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("closeEvent moves an OPEN event to CLOSED")
    void closeEvent() throws EventSystemException {
        createSampleEvent(10);
        Event closed = service.closeEvent("E1");

        assertEquals(EventStatus.CLOSED, closed.getStatus());
        assertEquals(EventStatus.CLOSED, service.getEvent("E1").getStatus());
    }

    /**
     * Closing a CANCELED event is rejected.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("closeEvent on a CANCELED event throws")
    void closeCanceledEventThrows() throws EventSystemException {
        createSampleEvent(10);
        service.cancelEvent("E1");

        assertThrows(InvalidStatusTransitionException.class, () -> service.closeEvent("E1"));
        assertEquals(EventStatus.CANCELED, service.getEvent("E1").getStatus());
    }

    /**
     * Canceling an event makes it CANCELED; canceling again is rejected.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("cancelEvent moves the event to CANCELED and cannot repeat")
    void cancelEvent() throws EventSystemException {
        createSampleEvent(10);
        Event canceled = service.cancelEvent("E1");

        assertEquals(EventStatus.CANCELED, canceled.getStatus());
        assertThrows(InvalidStatusTransitionException.class, () -> service.cancelEvent("E1"));
    }

    /**
     * Closing or canceling an unknown event throws EventNotFoundException.
     */
    @Test
    @DisplayName("close and cancel on unknown id throw EventNotFoundException")
    void closeOrCancelUnknownEventThrows() {
        assertThrows(EventNotFoundException.class, () -> service.closeEvent("NOPE"));
        assertThrows(EventNotFoundException.class, () -> service.cancelEvent("NOPE"));
    }

    /**
     * Every custom exception can be caught as the common base type.
     */
    @Test
    @DisplayName("custom exceptions share the EventSystemException base type")
    void exceptionsShareBaseType() {
        EventSystemException ex = assertThrows(EventSystemException.class, () -> service.getEvent("NOPE"));
        assertTrue(ex instanceof EventNotFoundException);
    }

    /**
     * The service requires non-null collaborators.
     */
    @Test
    @DisplayName("constructor rejects null arguments")
    void constructorRejectsNulls() {
        assertThrows(IllegalArgumentException.class,
                () -> new EventService(null, registrationRepository, clockAt(NOW)));
        assertThrows(IllegalArgumentException.class,
                () -> new EventService(eventRepository, null, clockAt(NOW)));
        assertThrows(IllegalArgumentException.class,
                () -> new EventService(eventRepository, registrationRepository, null));
    }
}
