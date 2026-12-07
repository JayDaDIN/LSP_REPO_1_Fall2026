package org.howard.edu.lsp.project.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Unit tests for {@link Attendee}: construction, validation, and equality.
 */
class AttendeeTest {

    /**
     * Creates the test class; JUnit creates a new instance for each test.
     */
    AttendeeTest() {
    }

    /**
     * A new attendee stores every field and builds a full name.
     */
    @Test
    @DisplayName("constructor stores all fields")
    void constructorStoresFields() {
        Attendee attendee = new Attendee("A1", "Jordan", "Smith", "jordan.smith@howard.edu");

        assertEquals("A1", attendee.getId());
        assertEquals("Jordan", attendee.getFirstName());
        assertEquals("Smith", attendee.getLastName());
        assertEquals("Jordan Smith", attendee.getFullName());
        assertEquals("jordan.smith@howard.edu", attendee.getEmail());
    }

    /**
     * Surrounding whitespace is removed from every field.
     */
    @Test
    @DisplayName("constructor trims fields")
    void constructorTrimsFields() {
        Attendee attendee = new Attendee(" A1 ", " Jordan ", " Smith ", " js@howard.edu ");
        assertEquals("A1", attendee.getId());
        assertEquals("Jordan Smith", attendee.getFullName());
        assertEquals("js@howard.edu", attendee.getEmail());
    }

    /**
     * Missing or blank names and ids are rejected.
     */
    @Test
    @DisplayName("null or blank id and names are rejected")
    void missingValuesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Attendee(null, "J", "S", "j@h.edu"));
        assertThrows(IllegalArgumentException.class, () -> new Attendee(" ", "J", "S", "j@h.edu"));
        assertThrows(IllegalArgumentException.class, () -> new Attendee("A1", "", "S", "j@h.edu"));
        assertThrows(IllegalArgumentException.class, () -> new Attendee("A1", "J", null, "j@h.edu"));
    }

    /**
     * Missing or malformed email addresses are rejected.
     *
     * @param email an invalid email address
     */
    @ParameterizedTest(name = "rejects email \"{0}\"")
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "no-at-sign", "@howard.edu", "jordan@", "a@b@howard.edu"})
    void invalidEmailIsRejected(String email) {
        assertThrows(IllegalArgumentException.class, () -> new Attendee("A1", "Jordan", "Smith", email));
    }

    /**
     * Attendees with the same id are equal; different ids are not.
     */
    @Test
    @DisplayName("equality is based on id")
    void equalityIsBasedOnId() {
        Attendee first = new Attendee("A1", "Jordan", "Smith", "js@howard.edu");
        Attendee sameId = new Attendee("A1", "Other", "Person", "other@howard.edu");
        Attendee otherId = new Attendee("A2", "Jordan", "Smith", "js@howard.edu");

        assertEquals(first, sameId);
        assertEquals(first.hashCode(), sameId.hashCode());
        assertNotEquals(first, otherId);
        assertNotEquals(first, null);
    }

    /**
     * The string form includes the id, full name, and email.
     */
    @Test
    @DisplayName("toString includes id, name, and email")
    void toStringIncludesKeyFields() {
        String text = new Attendee("A1", "Jordan", "Smith", "js@howard.edu").toString();
        assertTrue(text.contains("A1"));
        assertTrue(text.contains("Jordan Smith"));
        assertTrue(text.contains("js@howard.edu"));
    }
}
