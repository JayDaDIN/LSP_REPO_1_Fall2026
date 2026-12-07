package org.howard.edu.lsp.project.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.howard.edu.lsp.project.exception.InvalidStatusTransitionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link Registration}: construction, validation, and cancellation.
 */
class RegistrationTest {

    /** A fixed registration timestamp used by the tests. */
    private static final LocalDateTime TIMESTAMP = LocalDateTime.of(2026, 12, 1, 9, 30);

    /** The attendee who registered. */
    private Attendee attendee;
    /** The event registered for. */
    private Event event;

    /**
     * Creates the test class; JUnit creates a new instance for each test.
     */
    RegistrationTest() {
    }

    /**
     * Creates an attendee and an event before each test.
     */
    @BeforeEach
    void setUp() {
        attendee = new Attendee("A1", "Jordan", "Smith", "js@howard.edu");
        event = new Event("E1", "Career Fair", "Meet employers", "Blackburn Center",
                LocalDateTime.of(2026, 12, 15, 10, 0), 50);
    }

    /**
     * A new registration links exactly one attendee to one event and starts ACTIVE.
     */
    @Test
    @DisplayName("constructor stores fields and starts ACTIVE")
    void constructorStoresFields() {
        Registration registration = new Registration("REG-1", attendee, event, TIMESTAMP);

        assertEquals("REG-1", registration.getId());
        assertSame(attendee, registration.getAttendee());
        assertSame(event, registration.getEvent());
        assertEquals(TIMESTAMP, registration.getTimestamp());
        assertEquals(RegistrationStatus.ACTIVE, registration.getStatus());
        assertTrue(registration.isActive());
    }

    /**
     * Missing values are rejected.
     */
    @Test
    @DisplayName("null or blank values are rejected")
    void missingValuesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Registration(" ", attendee, event, TIMESTAMP));
        assertThrows(IllegalArgumentException.class, () -> new Registration("R", null, event, TIMESTAMP));
        assertThrows(IllegalArgumentException.class, () -> new Registration("R", attendee, null, TIMESTAMP));
        assertThrows(IllegalArgumentException.class, () -> new Registration("R", attendee, event, null));
    }

    /**
     * Canceling an ACTIVE registration makes it CANCELED.
     * @throws InvalidStatusTransitionException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("cancel moves ACTIVE to CANCELED")
    void cancelActiveRegistration() throws InvalidStatusTransitionException {
        Registration registration = new Registration("REG-1", attendee, event, TIMESTAMP);
        registration.cancel();

        assertEquals(RegistrationStatus.CANCELED, registration.getStatus());
        assertFalse(registration.isActive());
    }

    /**
     * Canceling an already CANCELED registration is rejected.
     * @throws InvalidStatusTransitionException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("canceling twice throws")
    void cancelTwiceThrows() throws InvalidStatusTransitionException {
        Registration registration = new Registration("REG-1", attendee, event, TIMESTAMP);
        registration.cancel();

        assertThrows(InvalidStatusTransitionException.class, registration::cancel);
        assertEquals(RegistrationStatus.CANCELED, registration.getStatus());
    }

    /**
     * Registrations with the same id are equal; different ids are not.
     */
    @Test
    @DisplayName("equality is based on id")
    void equalityIsBasedOnId() {
        Registration first = new Registration("REG-1", attendee, event, TIMESTAMP);
        Registration sameId = new Registration("REG-1", attendee, event, TIMESTAMP.plusHours(1));
        Registration otherId = new Registration("REG-2", attendee, event, TIMESTAMP);

        assertEquals(first, sameId);
        assertEquals(first.hashCode(), sameId.hashCode());
        assertNotEquals(first, otherId);
    }

    /**
     * The string form includes the registration, attendee, and event ids and the status.
     */
    @Test
    @DisplayName("toString includes ids and status")
    void toStringIncludesKeyFields() {
        String text = new Registration("REG-1", attendee, event, TIMESTAMP).toString();
        assertTrue(text.contains("REG-1"));
        assertTrue(text.contains("A1"));
        assertTrue(text.contains("E1"));
        assertTrue(text.contains("ACTIVE"));
    }
}
