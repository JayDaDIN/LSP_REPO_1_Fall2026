package org.howard.edu.lsp.project.service;

import java.util.List;

import org.howard.edu.lsp.project.exception.AttendeeNotFoundException;
import org.howard.edu.lsp.project.exception.DuplicateAttendeeException;
import org.howard.edu.lsp.project.model.Attendee;
import org.howard.edu.lsp.project.repository.AttendeeRepository;

/**
 * Creates and retrieves attendee records, making sure no two attendees share an
 * identifier.
 */
public class AttendeeService {

    /** Where attendees are stored. */
    private final AttendeeRepository attendeeRepository;

    /**
     * Creates an attendee service.
     *
     * @param attendeeRepository where attendees are stored
     * @throws IllegalArgumentException if the repository is null
     */
    public AttendeeService(AttendeeRepository attendeeRepository) {
        if (attendeeRepository == null) {
            throw new IllegalArgumentException("Attendee repository must not be null");
        }
        this.attendeeRepository = attendeeRepository;
    }

    /**
     * Creates and stores a new attendee.
     *
     * @param id unique attendee identifier
     * @param firstName first name
     * @param lastName last name
     * @param email email address
     * @return the new attendee
     * @throws DuplicateAttendeeException if an attendee with this id already exists
     * @throws IllegalArgumentException if any value is null or blank, or the email is not well formed
     */
    public Attendee createAttendee(String id, String firstName, String lastName, String email)
            throws DuplicateAttendeeException {
        Attendee attendee = new Attendee(id, firstName, lastName, email);
        if (attendeeRepository.existsById(attendee.getId())) {
            throw new DuplicateAttendeeException(
                    "An attendee with id " + attendee.getId() + " already exists");
        }
        attendeeRepository.save(attendee);
        return attendee;
    }

    /**
     * Retrieves an attendee by identifier.
     *
     * @param id the attendee id
     * @return the attendee
     * @throws AttendeeNotFoundException if no attendee has this id
     */
    public Attendee getAttendee(String id) throws AttendeeNotFoundException {
        return attendeeRepository.findById(id)
                .orElseThrow(() -> new AttendeeNotFoundException("No attendee found with id " + id));
    }

    /**
     * Retrieves every attendee.
     *
     * @return an unmodifiable list of all attendees
     */
    public List<Attendee> getAllAttendees() {
        return attendeeRepository.findAll();
    }
}
