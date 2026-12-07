package org.howard.edu.lsp.project.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.howard.edu.lsp.project.exception.AttendeeNotFoundException;
import org.howard.edu.lsp.project.exception.DuplicateRegistrationException;
import org.howard.edu.lsp.project.exception.EventFullException;
import org.howard.edu.lsp.project.exception.EventNotFoundException;
import org.howard.edu.lsp.project.exception.EventNotOpenException;
import org.howard.edu.lsp.project.exception.InvalidStatusTransitionException;
import org.howard.edu.lsp.project.exception.RegistrationNotFoundException;
import org.howard.edu.lsp.project.model.Attendee;
import org.howard.edu.lsp.project.model.Event;
import org.howard.edu.lsp.project.model.Registration;
import org.howard.edu.lsp.project.repository.AttendeeRepository;
import org.howard.edu.lsp.project.repository.EventRepository;
import org.howard.edu.lsp.project.repository.RegistrationRepository;

/**
 * Registers attendees for events, cancels registrations, and answers questions
 * about who is attending what. It enforces the registration rules: the attendee
 * and event must exist, the event must be OPEN, the event must have a free seat,
 * and the attendee must not already hold an active registration for the event.
 */
public class RegistrationService {

    /** Prefix for generated registration identifiers. */
    private static final String REGISTRATION_ID_PREFIX = "REG-";

    /** Where events are stored. */
    private final EventRepository eventRepository;
    /** Where attendees are stored. */
    private final AttendeeRepository attendeeRepository;
    /** Where registrations are stored. */
    private final RegistrationRepository registrationRepository;
    /** Source of the current date and time; replaceable in tests. */
    private final Clock clock;

    /**
     * Creates a registration service that timestamps registrations with the system clock.
     *
     * @param eventRepository where events are stored
     * @param attendeeRepository where attendees are stored
     * @param registrationRepository where registrations are stored
     */
    public RegistrationService(EventRepository eventRepository, AttendeeRepository attendeeRepository,
                               RegistrationRepository registrationRepository) {
        this(eventRepository, attendeeRepository, registrationRepository, Clock.systemDefaultZone());
    }

    /**
     * Creates a registration service with an explicit clock for timestamps.
     *
     * @param eventRepository where events are stored
     * @param attendeeRepository where attendees are stored
     * @param registrationRepository where registrations are stored
     * @param clock the clock used to timestamp registrations
     * @throws IllegalArgumentException if any argument is null
     */
    public RegistrationService(EventRepository eventRepository, AttendeeRepository attendeeRepository,
                               RegistrationRepository registrationRepository, Clock clock) {
        if (eventRepository == null || attendeeRepository == null
                || registrationRepository == null || clock == null) {
            throw new IllegalArgumentException("Repositories and clock must not be null");
        }
        this.eventRepository = eventRepository;
        this.attendeeRepository = attendeeRepository;
        this.registrationRepository = registrationRepository;
        this.clock = clock;
    }

    /**
     * Registers an attendee for an event. The checks run in this order: the
     * attendee exists, the event exists, the event is OPEN, the attendee is not
     * already registered, and the event has a free seat.
     *
     * @param attendeeId the attendee id
     * @param eventId the event id
     * @return the new ACTIVE registration
     * @throws AttendeeNotFoundException if no attendee has this id
     * @throws EventNotFoundException if no event has this id
     * @throws EventNotOpenException if the event is CLOSED or CANCELED
     * @throws DuplicateRegistrationException if the attendee already has an active registration for the event
     * @throws EventFullException if every seat is already taken
     */
    public Registration register(String attendeeId, String eventId)
            throws AttendeeNotFoundException, EventNotFoundException, EventNotOpenException,
            DuplicateRegistrationException, EventFullException {
        Attendee attendee = findAttendee(attendeeId);
        Event event = findEvent(eventId);

        if (!event.isOpen()) {
            throw new EventNotOpenException(
                    "Event " + eventId + " is " + event.getStatus() + " and is not accepting registrations");
        }
        if (hasActiveRegistration(attendeeId, eventId)) {
            throw new DuplicateRegistrationException(
                    "Attendee " + attendeeId + " is already registered for event " + eventId);
        }
        if (registrationRepository.countActiveByEventId(eventId) >= event.getMaxCapacity()) {
            throw new EventFullException(
                    "Event " + eventId + " has reached its capacity of " + event.getMaxCapacity());
        }

        Registration registration = new Registration(
                nextRegistrationId(), attendee, event, LocalDateTime.now(clock));
        registrationRepository.save(registration);
        return registration;
    }

    /**
     * Cancels a registration, which frees its seat for another attendee.
     *
     * @param registrationId the registration id
     * @return the canceled registration
     * @throws RegistrationNotFoundException if no registration has this id
     * @throws InvalidStatusTransitionException if the registration is already canceled
     */
    public Registration cancelRegistration(String registrationId)
            throws RegistrationNotFoundException, InvalidStatusTransitionException {
        Registration registration = getRegistration(registrationId);
        registration.cancel();
        registrationRepository.save(registration);
        return registration;
    }

    /**
     * Retrieves a registration by identifier.
     *
     * @param registrationId the registration id
     * @return the registration
     * @throws RegistrationNotFoundException if no registration has this id
     */
    public Registration getRegistration(String registrationId) throws RegistrationNotFoundException {
        return registrationRepository.findById(registrationId)
                .orElseThrow(() -> new RegistrationNotFoundException(
                        "No registration found with id " + registrationId));
    }

    /**
     * Lists the attendees with an ACTIVE registration for an event, in registration order.
     *
     * @param eventId the event id
     * @return an unmodifiable list of registered attendees; empty if there are none
     * @throws EventNotFoundException if no event has this id
     */
    public List<Attendee> getAttendeesForEvent(String eventId) throws EventNotFoundException {
        findEvent(eventId);
        List<Attendee> attendees = new ArrayList<>();
        for (Registration registration : registrationRepository.findByEventId(eventId)) {
            if (registration.isActive()) {
                attendees.add(registration.getAttendee());
            }
        }
        return Collections.unmodifiableList(attendees);
    }

    /**
     * Lists the events an attendee holds an ACTIVE registration for, in registration order.
     *
     * @param attendeeId the attendee id
     * @return an unmodifiable list of events; empty if there are none
     * @throws AttendeeNotFoundException if no attendee has this id
     */
    public List<Event> getEventsForAttendee(String attendeeId) throws AttendeeNotFoundException {
        findAttendee(attendeeId);
        List<Event> events = new ArrayList<>();
        for (Registration registration : registrationRepository.findByAttendeeId(attendeeId)) {
            if (registration.isActive()) {
                events.add(registration.getEvent());
            }
        }
        return Collections.unmodifiableList(events);
    }

    /**
     * Returns how many seats are still free for an event.
     *
     * @param eventId the event id
     * @return the maximum capacity minus the number of active registrations
     * @throws EventNotFoundException if no event has this id
     */
    public int getRemainingCapacity(String eventId) throws EventNotFoundException {
        Event event = findEvent(eventId);
        return event.getMaxCapacity() - registrationRepository.countActiveByEventId(eventId);
    }

    /**
     * Looks up an event or reports that it does not exist.
     *
     * @param eventId the event id
     * @return the event
     * @throws EventNotFoundException if no event has this id
     */
    private Event findEvent(String eventId) throws EventNotFoundException {
        return eventRepository.findById(eventId)
                .orElseThrow(() -> new EventNotFoundException("No event found with id " + eventId));
    }

    /**
     * Looks up an attendee or reports that they do not exist.
     *
     * @param attendeeId the attendee id
     * @return the attendee
     * @throws AttendeeNotFoundException if no attendee has this id
     */
    private Attendee findAttendee(String attendeeId) throws AttendeeNotFoundException {
        return attendeeRepository.findById(attendeeId)
                .orElseThrow(() -> new AttendeeNotFoundException("No attendee found with id " + attendeeId));
    }

    /**
     * Checks whether an attendee already holds an ACTIVE registration for an event.
     * Canceled registrations do not count, so an attendee may register again after canceling.
     *
     * @param attendeeId the attendee id
     * @param eventId the event id
     * @return {@code true} if an active registration exists
     */
    private boolean hasActiveRegistration(String attendeeId, String eventId) {
        for (Registration registration : registrationRepository.findByEventId(eventId)) {
            if (registration.isActive() && registration.getAttendee().getId().equals(attendeeId)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Generates the next registration identifier, such as {@code REG-1}. Registrations
     * are never deleted, so the stored count plus one is always unused.
     *
     * @return a new, unique registration id
     */
    private String nextRegistrationId() {
        return REGISTRATION_ID_PREFIX + (registrationRepository.count() + 1);
    }
}
