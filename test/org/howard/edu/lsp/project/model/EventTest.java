package org.howard.edu.lsp.project.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.howard.edu.lsp.project.exception.InvalidStatusTransitionException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link Event}: construction, validation, detail updates, and
 * status transitions.
 */
class EventTest {

    /** A fixed event date used by the tests. */
    private static final LocalDateTime DATE = LocalDateTime.of(2026, 12, 15, 18, 0);

    /** The event registered for. */
    private Event event;

    /**
     * Creates the test class; JUnit creates a new instance for each test.
     */
    EventTest() {
    }

    /**
     * Creates a fresh OPEN event before each test.
     */
    @BeforeEach
    void setUp() {
        event = new Event("E1", "Homecoming Concert", "Annual concert", "Cramton Auditorium", DATE, 100);
    }

    /**
     * A new event stores every field and starts OPEN.
     */
    @Test
    @DisplayName("constructor stores all fields and starts OPEN")
    void constructorStoresFields() {
        assertEquals("E1", event.getId());
        assertEquals("Homecoming Concert", event.getName());
        assertEquals("Annual concert", event.getDescription());
        assertEquals("Cramton Auditorium", event.getLocation());
        assertEquals(DATE, event.getDateTime());
        assertEquals(100, event.getMaxCapacity());
        assertEquals(EventStatus.OPEN, event.getStatus());
        assertTrue(event.isOpen());
    }

    /**
     * Surrounding whitespace is removed from text fields.
     */
    @Test
    @DisplayName("constructor trims text fields")
    void constructorTrimsText() {
        Event trimmed = new Event("  E2 ", " Name ", " Desc ", " Loc ", DATE, 5);
        assertEquals("E2", trimmed.getId());
        assertEquals("Name", trimmed.getName());
        assertEquals("Desc", trimmed.getDescription());
        assertEquals("Loc", trimmed.getLocation());
    }

    /**
     * A capacity of exactly one is the smallest allowed value.
     */
    @Test
    @DisplayName("capacity of 1 is accepted (lower boundary)")
    void capacityOfOneIsAccepted() {
        Event small = new Event("E2", "Office Hours", "One on one", "Douglass Hall", DATE, 1);
        assertEquals(1, small.getMaxCapacity());
    }

    /**
     * A capacity of zero or less is rejected.
     */
    @Test
    @DisplayName("capacity below 1 is rejected")
    void capacityBelowOneIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Event("E2", "Name", "Desc", "Loc", DATE, 0));
        assertThrows(IllegalArgumentException.class,
                () -> new Event("E2", "Name", "Desc", "Loc", DATE, -5));
    }

    /**
     * Missing or blank required values are rejected.
     */
    @Test
    @DisplayName("null or blank required values are rejected")
    void missingValuesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Event(null, "N", "D", "L", DATE, 1));
        assertThrows(IllegalArgumentException.class, () -> new Event("  ", "N", "D", "L", DATE, 1));
        assertThrows(IllegalArgumentException.class, () -> new Event("E2", "", "D", "L", DATE, 1));
        assertThrows(IllegalArgumentException.class, () -> new Event("E2", "N", null, "L", DATE, 1));
        assertThrows(IllegalArgumentException.class, () -> new Event("E2", "N", "D", " ", DATE, 1));
        assertThrows(IllegalArgumentException.class, () -> new Event("E2", "N", "D", "L", null, 1));
    }

    /**
     * Updating details changes the editable fields but not the id or status.
     */
    @Test
    @DisplayName("updateDetails changes editable fields only")
    void updateDetailsChangesFields() {
        LocalDateTime newDate = DATE.plusDays(1);
        event.updateDetails("New Name", "New Desc", "Burr Gym", newDate, 250);

        assertEquals("E1", event.getId());
        assertEquals("New Name", event.getName());
        assertEquals("New Desc", event.getDescription());
        assertEquals("Burr Gym", event.getLocation());
        assertEquals(newDate, event.getDateTime());
        assertEquals(250, event.getMaxCapacity());
        assertEquals(EventStatus.OPEN, event.getStatus());
    }

    /**
     * An update with an invalid value is rejected and leaves every field unchanged.
     */
    @Test
    @DisplayName("invalid update leaves the event unchanged")
    void invalidUpdateLeavesEventUnchanged() {
        assertThrows(IllegalArgumentException.class,
                () -> event.updateDetails("Changed", "Changed", "Changed", DATE.plusDays(3), 0));

        assertEquals("Homecoming Concert", event.getName());
        assertEquals("Annual concert", event.getDescription());
        assertEquals("Cramton Auditorium", event.getLocation());
        assertEquals(DATE, event.getDateTime());
        assertEquals(100, event.getMaxCapacity());
    }

    /**
     * Closing an OPEN event makes it CLOSED.
     * @throws InvalidStatusTransitionException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("close moves OPEN to CLOSED")
    void closeOpenEvent() throws InvalidStatusTransitionException {
        event.close();
        assertEquals(EventStatus.CLOSED, event.getStatus());
        assertFalse(event.isOpen());
    }

    /**
     * Closing an already CLOSED event is rejected.
     * @throws InvalidStatusTransitionException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("closing a CLOSED event throws")
    void closeClosedEventThrows() throws InvalidStatusTransitionException {
        event.close();
        assertThrows(InvalidStatusTransitionException.class, () -> event.close());
        assertEquals(EventStatus.CLOSED, event.getStatus());
    }

    /**
     * Closing a CANCELED event is rejected and the event stays CANCELED.
     * @throws InvalidStatusTransitionException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("closing a CANCELED event throws")
    void closeCanceledEventThrows() throws InvalidStatusTransitionException {
        event.cancel();
        assertThrows(InvalidStatusTransitionException.class, () -> event.close());
        assertEquals(EventStatus.CANCELED, event.getStatus());
    }

    /**
     * Canceling an OPEN event makes it CANCELED.
     * @throws InvalidStatusTransitionException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("cancel moves OPEN to CANCELED")
    void cancelOpenEvent() throws InvalidStatusTransitionException {
        event.cancel();
        assertEquals(EventStatus.CANCELED, event.getStatus());
        assertFalse(event.isOpen());
    }

    /**
     * A CLOSED event may still be canceled.
     * @throws InvalidStatusTransitionException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("cancel moves CLOSED to CANCELED")
    void cancelClosedEvent() throws InvalidStatusTransitionException {
        event.close();
        event.cancel();
        assertEquals(EventStatus.CANCELED, event.getStatus());
    }

    /**
     * Canceling an already CANCELED event is rejected.
     * @throws InvalidStatusTransitionException if an operation fails unexpectedly, which fails the test
     */
    @Test
    @DisplayName("canceling a CANCELED event throws")
    void cancelCanceledEventThrows() throws InvalidStatusTransitionException {
        event.cancel();
        assertThrows(InvalidStatusTransitionException.class, () -> event.cancel());
    }

    /**
     * Events with the same id are equal and share a hash code; different ids are not equal.
     */
    @Test
    @DisplayName("equality is based on id")
    void equalityIsBasedOnId() {
        Event sameId = new Event("E1", "Other", "Other", "Other", DATE.plusDays(9), 3);
        Event otherId = new Event("E2", "Homecoming Concert", "Annual concert", "Cramton Auditorium", DATE, 100);

        assertEquals(event, sameId);
        assertEquals(event.hashCode(), sameId.hashCode());
        assertNotEquals(event, otherId);
        assertNotEquals(event, null);
        assertNotEquals(event, "E1");
    }

    /**
     * The string form includes the id, name, and status.
     */
    @Test
    @DisplayName("toString includes id, name, and status")
    void toStringIncludesKeyFields() {
        String text = event.toString();
        assertTrue(text.contains("E1"));
        assertTrue(text.contains("Homecoming Concert"));
        assertTrue(text.contains("OPEN"));
    }
}
