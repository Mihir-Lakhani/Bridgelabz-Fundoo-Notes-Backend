/*
 * Checks that due reminders are placed on the RabbitMQ queue once.
 * JUnit checks the result for the given inputs.
 */
package com.bridgelabz.fundoonotes.service;

import com.bridgelabz.fundoonotes.config.RabbitMqConfig;
import com.bridgelabz.fundoonotes.entity.AppUser;
import com.bridgelabz.fundoonotes.entity.Note;
import com.bridgelabz.fundoonotes.repository.NoteRepository;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RabbitReminderPublisherTest {
    private final NoteRepository notes = mock(NoteRepository.class);
    private final RabbitTemplate rabbit = mock(RabbitTemplate.class);
    private final RabbitReminderPublisher publisher = new RabbitReminderPublisher(notes, rabbit);

    // Check the behavior described by this test.
    @Test
    void queuesDueNoteAndMarksItQueued() {
        Note note = new Note("Meeting", "Call team", new AppUser("Mihir", "m@example.com", "hash"));
        ReflectionTestUtils.setField(note, "id", 9L);
        note.setReminderAt(Instant.now().minusSeconds(30));
        when(notes.findByReminderAtLessThanEqualAndReminderQueuedFalseAndReminderSentFalseAndTrashedFalse(any()))
                .thenReturn(List.of(note));

        publisher.publishDueReminders();

        verify(rabbit).convertAndSend(RabbitMqConfig.REMINDER_QUEUE, "9");
        assertTrue(note.isReminderQueued());
        verify(notes).save(note);
    }
}
