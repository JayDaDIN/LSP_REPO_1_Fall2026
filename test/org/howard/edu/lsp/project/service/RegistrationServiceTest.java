package org.howard.edu.lsp.project.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import org.howard.edu.lsp.project.exception.AttendeeNotFoundException;
import org.howard.edu.lsp.project.exception.DuplicateRegistrationException;
import org.howard.edu.lsp.project.exception.EventFullException;
import org.howard.edu.lsp.project.exception.EventNotFoundException;
import org.howard.edu.lsp.project.exception.EventNotOpenException;
import org.howard.edu.lsp.project.exception.EventSystemException;
import org.howard.edu.lsp.project.exception.InvalidStatusTransitionException;
import org.howard.edu.lsp.project.exception.RegistrationNotFoundException;
import org.howard.edu.lsp.project.model.Attendee;
import org.howard.edu.lsp.project.model.Event;
import org.howard.edu.lsp.project.model.Registration;
import org.howard.edu.lsp.project.model.RegistrationStatus;
import org.howard.edu.lsp.project.repository.InMemoryAttendeeRepository;
import org.howard.edu.lsp.project.repository.InMemoryEventRepository;
import org.howard.edu.lsp.project.repository.InMemoryRegistrationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link RegistrationService}: registering, canceling, and the event and
 * attendee queries, with every registration business rule.
 */
class RegistrationServiceTest {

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
    /** Service used to create and change sample events. */
    private EventService eventService;
    /** Service used to create sample attendees. */
    private AttendeeService attendeeService;
    /** The service under test, recreated before each test. */
    private RegistrationService service;

    /**
     * Creates the test class; JUnit creates a new instance for each test.
     */
    RegistrationServiceTest() {
    }

    /**
     * Creates the three services over shared empty repositories, then adds one
     * event with capacity 2 ("E1"), a second event ("E2"), and three attendees.
     *
     * @throws EventSystemException never, because the sample ids are unique
     */
    @BeforeEach
    void setUp() throws EventSystemException {
        Clock clock = Clock.fixed(NOW.toInstant(ZoneOffset.UTC), ZoneOffset.UTC);
        eventRepository = new InMemoryEventRepository();
        attendeeRepository = new InMemoryAttendeeRepository();
        registrationRepository = new InMemoryRegistrationRepository();
        eventService = new EventService(eventRepository, registrationRepository, clock);
        attendeeService = new AttendeeService(attendeeRepository);
        service = new RegistrationService(eventRepository, attendeeRepository, registrationRepository, clock);

        eventService.createEvent("E1", "Study Jam", "Group study", "Founders Library", EVENT_DATE, 2);
        eventService.createEvent("E2", "Career Fair", "Meet employers", "Blackburn Center", EVENT_DATE, 50);
        attendeeService.createAttendee("A1", "Jordan", "Smith", "js@howard.edu");
        attendeeService.createAttendee("A2", "Taylor", "Jones", "tj@howard.edu");
        attendeeService.createAttendee("A3", "Morgan", "Lee", "ml@howard.edu");
    }

    /**
     * A valid registration is ACTIVE, timestamped by the clock, and linked to the
     * right attendee and event.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("register creates an ACTIVE, timestamped registration")
    void registerSucceeds() throws EventSystemException {
        Registration registration = service.register("A1", "E1");

        assertEquals(RegistrationStatus.ACTIVE, registration.getStatus());
        assertEquals(NOW, registration.getTimestamp());
        assertSame(attendeeService.getAttendee("A1"), registration.getAttendee());
        assertSame(eventService.getEvent("E1"), registration.getEvent());
        assertSame(registration, service.getRegistration(registration.getId()));
        assertEquals(1, service.getRemainingCapacity("E1"));
    }

    /**
     * Each registration gets a different id.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("registration ids are unique")
    void registrationIdsAreUnique() throws EventSystemException {
        Registration first = service.register("A1", "E1");
        Registration second = service.register("A2", "E1");
        Registration third = service.register("A1", "E2");

        assertNotEquals(first.getId(), second.getId());
        assertNotEquals(second.getId(), third.getId());
        assertNotEquals(first.getId(), third.getId());
    }

    /**
     * Registering an unknown attendee is rejected.
     */
    @Test
    @DisplayName("unknown attendee throws AttendeeNotFoundException")
    void unknownAttendeeIsRejected() {
        assertThrows(AttendeeNotFoundException.class, () -> service.register("NOPE", "E1"));
    }

    /**
     * Registering for an unknown event is rejected.
     */
    @Test
    @DisplayName("unknown event throws EventNotFoundException")
    void unknownEventIsRejected() {
        assertThrows(EventNotFoundException.class, () -> service.register("A1", "NOPE"));
    }

    /**
     * A CLOSED event does not accept registrations.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("CLOSED event throws EventNotOpenException")
    void closedEventIsRejected() throws EventSystemException {
        eventService.closeEvent("E1");
        assertThrows(EventNotOpenException.class, () -> service.register("A1", "E1"));
        assertTrue(service.getAttendeesForEvent("E1").isEmpty());
    }

    /**
     * A CANCELED event does not accept registrations.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("CANCELED event throws EventNotOpenException")
    void canceledEventIsRejected() throws EventSystemException {
        eventService.cancelEvent("E1");
        assertThrows(EventNotOpenException.class, () -> service.register("A1", "E1"));
    }

    /**
     * An attendee cannot register twice for the same event.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("second registration for the same event throws DuplicateRegistrationException")
    void duplicateRegistrationIsRejected() throws EventSystemException {
        service.register("A1", "E1");

        assertThrows(DuplicateRegistrationException.class, () -> service.register("A1", "E1"));
        assertEquals(1, service.getAttendeesForEvent("E1").size());
    }

    /**
     * An attendee may register for several different events.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("an attendee may register for different events")
    void sameAttendeeDifferentEvents() throws EventSystemException {
        service.register("A1", "E1");
        service.register("A1", "E2");
        assertEquals(2, service.getEventsForAttendee("A1").size());
    }

    /**
     * Filling the last seat succeeds, and the next registration is rejected (boundary).
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("capacity is never exceeded (boundary at the last seat)")
    void capacityIsEnforced() throws EventSystemException {
        service.register("A1", "E1");
        service.register("A2", "E1");
        assertEquals(0, service.getRemainingCapacity("E1"));

        assertThrows(EventFullException.class, () -> service.register("A3", "E1"));
        assertEquals(2, service.getAttendeesForEvent("E1").size());
    }

    /**
     * When an attendee who is already registered tries again on a full event, the
     * duplicate is reported rather than the full event.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("duplicate is reported before full when both apply")
    void duplicateCheckedBeforeCapacity() throws EventSystemException {
        service.register("A1", "E1");
        service.register("A2", "E1");
        assertThrows(DuplicateRegistrationException.class, () -> service.register("A1", "E1"));
    }

    /**
     * Canceling a registration frees the seat for someone else.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("canceling a registration makes capacity available again")
    void cancelFreesCapacity() throws EventSystemException {
        Registration first = service.register("A1", "E1");
        service.register("A2", "E1");

        Registration canceled = service.cancelRegistration(first.getId());

        assertEquals(RegistrationStatus.CANCELED, canceled.getStatus());
        assertEquals(1, service.getRemainingCapacity("E1"));
        Registration third = service.register("A3", "E1");
        assertEquals(RegistrationStatus.ACTIVE, third.getStatus());
        assertEquals(0, service.getRemainingCapacity("E1"));
    }

    /**
     * After canceling, the same attendee may register again for the same event.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("an attendee may re-register after canceling")
    void reRegisterAfterCancel() throws EventSystemException {
        Registration first = service.register("A1", "E1");
        service.cancelRegistration(first.getId());

        Registration second = service.register("A1", "E1");

        assertNotEquals(first.getId(), second.getId());
        assertEquals(List.of(attendeeService.getAttendee("A1")), service.getAttendeesForEvent("E1"));
    }

    /**
     * Canceling the same registration twice is rejected.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("canceling a canceled registration throws")
    void cancelTwiceThrows() throws EventSystemException {
        Registration registration = service.register("A1", "E1");
        service.cancelRegistration(registration.getId());

        assertThrows(InvalidStatusTransitionException.class,
                () -> service.cancelRegistration(registration.getId()));
    }

    /**
     * Canceling or retrieving an unknown registration is rejected.
     */
    @Test
    @DisplayName("unknown registration id throws RegistrationNotFoundException")
    void unknownRegistrationThrows() {
        assertThrows(RegistrationNotFoundException.class, () -> service.cancelRegistration("REG-99"));
        assertThrows(RegistrationNotFoundException.class, () -> service.getRegistration("REG-99"));
    }

    /**
     * The attendee list for an event contains only active registrations, in order.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("getAttendeesForEvent lists only active attendees in order")
    void attendeesForEvent() throws EventSystemException {
        Registration r1 = service.register("A1", "E2");
        service.register("A2", "E2");
        service.register("A3", "E2");
        service.cancelRegistration(r1.getId());

        List<Attendee> attendees = service.getAttendeesForEvent("E2");

        assertEquals(List.of(attendeeService.getAttendee("A2"), attendeeService.getAttendee("A3")), attendees);
        assertThrows(UnsupportedOperationException.class, () -> attendees.add(null));
    }

    /**
     * An event with no registrations returns an empty attendee list.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("getAttendeesForEvent is empty when nobody registered")
    void attendeesForEventEmpty() throws EventSystemException {
        assertTrue(service.getAttendeesForEvent("E1").isEmpty());
    }

    /**
     * Asking for the attendees of an unknown event is rejected.
     */
    @Test
    @DisplayName("getAttendeesForEvent on unknown event throws")
    void attendeesForUnknownEventThrows() {
        assertThrows(EventNotFoundException.class, () -> service.getAttendeesForEvent("NOPE"));
    }

    /**
     * The event list for an attendee contains only active registrations, in order.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("getEventsForAttendee lists only active events in order")
    void eventsForAttendee() throws EventSystemException {
        service.register("A1", "E1");
        Registration r2 = service.register("A1", "E2");
        assertEquals(List.of(eventService.getEvent("E1"), eventService.getEvent("E2")),
                service.getEventsForAttendee("A1"));

        service.cancelRegistration(r2.getId());

        List<Event> events = service.getEventsForAttendee("A1");
        assertEquals(List.of(eventService.getEvent("E1")), events);
        assertThrows(UnsupportedOperationException.class, () -> events.add(null));
    }

    /**
     * An attendee with no registrations returns an empty event list.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("getEventsForAttendee is empty when the attendee has no registrations")
    void eventsForAttendeeEmpty() throws EventSystemException {
        assertTrue(service.getEventsForAttendee("A3").isEmpty());
    }

    /**
     * Asking for the events of an unknown attendee is rejected.
     */
    @Test
    @DisplayName("getEventsForAttendee on unknown attendee throws")
    void eventsForUnknownAttendeeThrows() {
        assertThrows(AttendeeNotFoundException.class, () -> service.getEventsForAttendee("NOPE"));
    }

    /**
     * Remaining capacity starts at the maximum and is rejected for unknown events.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("getRemainingCapacity starts at max and rejects unknown events")
    void remainingCapacity() throws EventSystemException {
        assertEquals(2, service.getRemainingCapacity("E1"));
        assertEquals(50, service.getRemainingCapacity("E2"));
        assertThrows(EventNotFoundException.class, () -> service.getRemainingCapacity("NOPE"));
    }

    /**
     * The service requires non-null collaborators.
     */
    @Test
    @DisplayName("constructor rejects null arguments")
    void constructorRejectsNulls() {
        Clock clock = Clock.fixed(Instant.EPOCH, ZoneOffset.UTC);
        assertThrows(IllegalArgumentException.class,
                () -> new RegistrationService(null, attendeeRepository, registrationRepository, clock));
        assertThrows(IllegalArgumentException.class,
                () -> new RegistrationService(eventRepository, null, registrationRepository, clock));
        assertThrows(IllegalArgumentException.class,
                () -> new RegistrationService(eventRepository, attendeeRepository, null, clock));
        assertThrows(IllegalArgumentException.class,
                () -> new RegistrationService(eventRepository, attendeeRepository, registrationRepository, null));
    }
}
