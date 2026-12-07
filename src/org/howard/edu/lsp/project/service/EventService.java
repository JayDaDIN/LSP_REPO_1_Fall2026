package org.howard.edu.lsp.project.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

import org.howard.edu.lsp.project.exception.DuplicateEventException;
import org.howard.edu.lsp.project.exception.EventModificationException;
import org.howard.edu.lsp.project.exception.EventNotFoundException;
import org.howard.edu.lsp.project.exception.InvalidStatusTransitionException;
import org.howard.edu.lsp.project.model.Event;
import org.howard.edu.lsp.project.repository.EventRepository;
import org.howard.edu.lsp.project.repository.RegistrationRepository;

/**
 * Manages the event lifecycle: creating, retrieving, updating, closing, and
 * canceling events. It enforces the rules that no two events share an identifier,
 * that events can only be changed before they take place, and that capacity can
 * never drop below the number of active registrations.
 */
public class EventService {

    /** Where events are stored. */
    private final EventRepository eventRepository;
    /** Where registrations are stored. */
    private final RegistrationRepository registrationRepository;
    /** Source of the current date and time; replaceable in tests. */
    private final Clock clock;

    /**
     * Creates an event service that uses the system clock to decide whether an
     * event date has passed.
     *
     * @param eventRepository where events are stored
     * @param registrationRepository where registrations are stored; used to count seats in use
     */
    public EventService(EventRepository eventRepository, RegistrationRepository registrationRepository) {
        this(eventRepository, registrationRepository, Clock.systemDefaultZone());
    }

    /**
     * Creates an event service with an explicit clock. Supplying a fixed clock lets
     * tests control what "now" is.
     *
     * @param eventRepository where events are stored
     * @param registrationRepository where registrations are stored; used to count seats in use
     * @param clock the clock used to read the current date and time
     * @throws IllegalArgumentException if any argument is null
     */
    public EventService(EventRepository eventRepository, RegistrationRepository registrationRepository,
                        Clock clock) {
        if (eventRepository == null || registrationRepository == null || clock == null) {
            throw new IllegalArgumentException("Repositories and clock must not be null");
        }
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
        this.clock = clock;
    }

    /**
     * Creates and stores a new OPEN event.
     *
     * @param id unique event identifier
     * @param name event name
     * @param description event description
     * @param location event location
     * @param dateTime when the event starts
     * @param maxCapacity maximum number of attendees; must be at least 1
     * @return the new event
     * @throws DuplicateEventException if an event with this id already exists
     * @throws IllegalArgumentException if any value is null or blank, or the capacity is less than 1
     */
    public Event createEvent(String id, String name, String description, String location,
                             LocalDateTime dateTime, int maxCapacity) throws DuplicateEventException {
        Event event = new Event(id, name, description, location, dateTime, maxCapacity);
        if (eventRepository.existsById(event.getId())) {
            throw new DuplicateEventException("An event with id " + event.getId() + " already exists");
        }
        eventRepository.save(event);
        return event;
    }

    /**
     * Retrieves an event by identifier.
     *
     * @param id the event id
     * @return the event
     * @throws EventNotFoundException if no event has this id
     */
    public Event getEvent(String id) throws EventNotFoundException {
        return eventRepository.findById(id)
                .orElseThrow(() -> new EventNotFoundException("No event found with id " + id));
    }

    /**
     * Retrieves every event.
     *
     * @return an unmodifiable list of all events
     */
    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    /**
     * Updates an event's name, description, location, date and time, and capacity.
     * The change is allowed only while the current time is before the event's
     * scheduled date and time, and only if the new capacity can still hold every
     * active registration.
     *
     * @param id the event id
     * @param name the new name
     * @param description the new description
     * @param location the new location
     * @param dateTime the new date and time
     * @param maxCapacity the new maximum capacity
     * @return the updated event
     * @throws EventNotFoundException if no event has this id
     * @throws EventModificationException if the event date has been reached, or the new
     *         capacity is below the number of active registrations
     * @throws IllegalArgumentException if any value is null or blank, or the capacity is less than 1
     */
    public Event updateEvent(String id, String name, String description, String location,
                             LocalDateTime dateTime, int maxCapacity)
            throws EventNotFoundException, EventModificationException {
        Event event = getEvent(id);
        if (!LocalDateTime.now(clock).isBefore(event.getDateTime())) {
            throw new EventModificationException(
                    "Event " + id + " cannot be modified on or after its date " + event.getDateTime());
        }
        int activeRegistrations = registrationRepository.countActiveByEventId(id);
        if (maxCapacity < activeRegistrations) {
            throw new EventModificationException("Capacity " + maxCapacity + " is below the "
                    + activeRegistrations + " active registrations for event " + id);
        }
        event.updateDetails(name, description, location, dateTime, maxCapacity);
        eventRepository.save(event);
        return event;
    }

    /**
     * Closes an event so it accepts no further registrations. Existing registrations are kept.
     *
     * @param id the event id
     * @return the closed event
     * @throws EventNotFoundException if no event has this id
     * @throws InvalidStatusTransitionException if the event is not OPEN
     */
    public Event closeEvent(String id) throws EventNotFoundException, InvalidStatusTransitionException {
        Event event = getEvent(id);
        event.close();
        eventRepository.save(event);
        return event;
    }

    /**
     * Cancels an event. Canceled events accept no registrations.
     *
     * @param id the event id
     * @return the canceled event
     * @throws EventNotFoundException if no event has this id
     * @throws InvalidStatusTransitionException if the event is already CANCELED
     */
    public Event cancelEvent(String id) throws EventNotFoundException, InvalidStatusTransitionException {
        Event event = getEvent(id);
        event.cancel();
        eventRepository.save(event);
        return event;
    }
}
