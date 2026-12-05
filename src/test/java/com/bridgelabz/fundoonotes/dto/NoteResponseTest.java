/*
 * Checks the main behavior of note response.
 * JUnit checks the result for the given inputs.
 */
package com.bridgelabz.fundoonotes.dto;

import com.bridgelabz.fundoonotes.entity.AppUser;
import com.bridgelabz.fundoonotes.entity.Label;
import com.bridgelabz.fundoonotes.entity.Note;
import java.time.Instant;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Tests the fields returned to the frontend for a note. */
class NoteResponseTest {
    @Test
    void mapsLabelsAndActiveReminder() {
        AppUser user = new AppUser("Mihir", "mihir@example.com", "hash");
        Note note = new Note("Plan", "Study", user);
        note.getLabels().add(new Label("Work", user));
        Instant due = Instant.parse("2030-01-01T10:00:00Z");
        note.setReminderAt(due);

        NoteResponse response = NoteResponse.from(note);

        // Check that the result matches the expected behavior.
        assertEquals("Plan", response.title());
        assertTrue(response.labels().contains("Work"));
        assertEquals(due, response.reminderAt());
    }

    @Test
    void sentReminderIsNotShown() {
        Note note = new Note("Plan", "Study", new AppUser("Mihir", "mihir@example.com", "hash"));
        note.setReminderAt(Instant.parse("2030-01-01T10:00:00Z"));
        note.markReminderSent();

        // Check that the result matches the expected behavior.
        assertNull(NoteResponse.from(note).reminderAt());
    }
}
