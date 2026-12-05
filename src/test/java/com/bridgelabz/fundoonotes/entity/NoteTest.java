/*
 * Checks the main behavior of note.
 * JUnit checks the result for the given inputs.
 */
package com.bridgelabz.fundoonotes.entity;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import org.junit.jupiter.api.Test;

/** Tests the note fields that change when a reminder or Trash state changes. */
class NoteTest {
    @Test
    void settingReminderResetsDeliveryFlags() {
        Note note = new Note("Read", "Chapter one", new AppUser("Mihir", "m@example.com", "hash"));
        note.setReminderSent(true);
        note.setReminderQueued(true);

        // A new reminder should be ready to send again.
        Instant due = Instant.parse("2030-01-01T10:00:00Z");
        note.setReminderAt(due);
        assertEquals(due, note.getReminderAt());
        assertFalse(note.isReminderSent());
        assertFalse(note.isReminderQueued());
    }

    @Test
    void sendingReminderClearsItsDate() {
        Note note = new Note("Read", "Chapter one", new AppUser("Mihir", "m@example.com", "hash"));
        note.setReminderAt(Instant.parse("2030-01-01T10:00:00Z"));
        note.setReminderQueued(true);

        // The reminder disappears from the active reminder list after delivery.
        note.markReminderSent();
        assertNull(note.getReminderAt());
        assertTrue(note.isReminderSent());
        assertFalse(note.isReminderQueued());
    }

    @Test
    void trashAndRestoreUpdateTrashDate() {
        Note note = new Note("Read", "Chapter one", new AppUser("Mihir", "m@example.com", "hash"));
        note.setTrashed(true);
        // Check that the result matches the expected behavior.
        assertTrue(note.isTrashed());
        assertNotNull(note.getTrashedAt());

        note.setTrashed(false);
        assertFalse(note.isTrashed());
        assertNull(note.getTrashedAt());
    }
}
