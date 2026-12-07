package org.howard.edu.lsp.project.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.howard.edu.lsp.project.exception.AttendeeNotFoundException;
import org.howard.edu.lsp.project.exception.DuplicateAttendeeException;
import org.howard.edu.lsp.project.exception.EventSystemException;
import org.howard.edu.lsp.project.model.Attendee;
import org.howard.edu.lsp.project.repository.InMemoryAttendeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link AttendeeService}: creating and retrieving attendees, and
 * preventing duplicate attendee identifiers.
 */
class AttendeeServiceTest {

    /** The service under test, recreated before each test. */
    private AttendeeService service;

    /**
     * Creates the test class; JUnit creates a new instance for each test.
     */
    AttendeeServiceTest() {
    }

    /**
     * Creates a service backed by an empty repository before each test.
     */
    @BeforeEach
    void setUp() {
        service = new AttendeeService(new InMemoryAttendeeRepository());
    }

    /**
     * Creating an attendee returns it and makes it retrievable by id.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("createAttendee stores an attendee that getAttendee returns")
    void createAndRetrieve() throws EventSystemException {
        Attendee created = service.createAttendee("A1", "Jordan", "Smith", "js@howard.edu");

        assertEquals("A1", created.getId());
        assertEquals("Jordan Smith", created.getFullName());
        assertSame(created, service.getAttendee("A1"));
    }

    /**
     * A second attendee with an existing id is rejected and the original is kept.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("duplicate attendee id throws DuplicateAttendeeException")
    void duplicateIdIsRejected() throws EventSystemException {
        service.createAttendee("A1", "Jordan", "Smith", "js@howard.edu");

        DuplicateAttendeeException ex = assertThrows(DuplicateAttendeeException.class,
                () -> service.createAttendee("A1", "Taylor", "Jones", "tj@howard.edu"));
        assertTrue(ex.getMessage().contains("A1"));
        assertEquals("Jordan", service.getAttendee("A1").getFirstName());
        assertEquals(1, service.getAllAttendees().size());
    }

    /**
     * Ids are compared after trimming, so " A1 " duplicates "A1".
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("duplicate check ignores surrounding whitespace")
    void duplicateIdWithWhitespaceIsRejected() throws EventSystemException {
        service.createAttendee("A1", "Jordan", "Smith", "js@howard.edu");
        assertThrows(DuplicateAttendeeException.class,
                () -> service.createAttendee(" A1 ", "Taylor", "Jones", "tj@howard.edu"));
    }

    /**
     * Retrieving an unknown id throws AttendeeNotFoundException.
     */
    @Test
    @DisplayName("unknown attendee id throws AttendeeNotFoundException")
    void unknownIdThrows() {
        assertThrows(AttendeeNotFoundException.class, () -> service.getAttendee("NOPE"));
        assertThrows(AttendeeNotFoundException.class, () -> service.getAttendee(null));
    }

    /**
     * Invalid attendee data is rejected and nothing is stored.
     */
    @Test
    @DisplayName("invalid attendee data is rejected and not stored")
    void invalidDataIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> service.createAttendee("A1", "Jordan", "Smith", "not-an-email"));
        assertTrue(service.getAllAttendees().isEmpty());
    }

    /**
     * getAllAttendees lists every attendee in creation order.
     * @throws EventSystemException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("getAllAttendees lists attendees in creation order")
    void getAllAttendees() throws EventSystemException {
        Attendee a1 = service.createAttendee("A1", "Jordan", "Smith", "js@howard.edu");
        Attendee a2 = service.createAttendee("A2", "Taylor", "Jones", "tj@howard.edu");
        assertEquals(List.of(a1, a2), service.getAllAttendees());
    }

    /**
     * The service requires a repository.
     */
    @Test
    @DisplayName("constructor rejects a null repository")
    void constructorRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> new AttendeeService(null));
    }
}
