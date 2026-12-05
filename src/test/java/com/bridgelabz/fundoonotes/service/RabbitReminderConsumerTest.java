/*
 * Checks that the RabbitMQ consumer sends a reminder only when it is due.
 * JUnit checks the result for the given inputs.
 */
package com.bridgelabz.fundoonotes.service;

import com.bridgelabz.fundoonotes.entity.AppUser;
import com.bridgelabz.fundoonotes.entity.Note;
import com.bridgelabz.fundoonotes.repository.NoteRepository;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RabbitReminderConsumerTest {
    private final NoteRepository notes = mock(NoteRepository.class);
    private final MailService mail = mock(MailService.class);
    private final RabbitReminderConsumer consumer = new RabbitReminderConsumer(notes, mail);

    // Check the behavior described by this test.
    @Test
    void sendsDueReminderThenClearsIt() {
        AppUser user = new AppUser("Mihir", "mihir@example.com", "hash");
        Note note = new Note("Meeting", "Call team", user);
        note.setReminderAt(Instant.now().minusSeconds(30));
        when(notes.findById(9L)).thenReturn(Optional.of(note));

        consumer.sendReminder("9");

        verify(mail).send("mihir@example.com", "Note reminder", "Meeting");
        assertNull(note.getReminderAt());
        verify(notes).save(note);
    }

    @Test
    void futureReminderIsLeftAlone() {
        Note note = new Note("Meeting", "Call team", new AppUser("Mihir", "m@example.com", "hash"));
        note.setReminderAt(Instant.now().plusSeconds(300));
        when(notes.findById(9L)).thenReturn(Optional.of(note));

        consumer.sendReminder("9");

        verifyNoInteractions(mail);
        verify(notes, never()).save(note);
    }
}
