/*
 * Checks the main behavior of note service impl.
 * JUnit checks the result for the given inputs.
 */
package com.bridgelabz.fundoonotes.service.impl;

import com.bridgelabz.fundoonotes.dto.NoteRequest;
import com.bridgelabz.fundoonotes.entity.AppUser;
import com.bridgelabz.fundoonotes.entity.Note;
import com.bridgelabz.fundoonotes.repository.LabelRepository;
import com.bridgelabz.fundoonotes.repository.NoteRepository;
import com.bridgelabz.fundoonotes.repository.UserRepository;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Tests note rules without starting the web server or database. */
class NoteServiceImplTest {
    private final NoteRepository notes = mock(NoteRepository.class);
    private final UserRepository users = mock(UserRepository.class);
    private final LabelRepository labels = mock(LabelRepository.class);
    private final NoteServiceImpl service = new NoteServiceImpl(notes, users, labels);
    private AppUser user;

    @BeforeEach
    void setUp() {
        user = new AppUser("Mihir", "mihir@example.com", "hash");
        ReflectionTestUtils.setField(user, "id", 1L);
        when(users.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(notes.save(any(Note.class))).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    void createsNoteForCurrentUser() {
        var result = service.create(new NoteRequest("Study", "Java"), user.getEmail());

        // Check that the result matches the expected behavior.
        assertEquals("Study", result.title());
        assertEquals("Java", result.description());
        verify(notes).save(argThat(note -> note.getOwner() == user));
    }

    @Test
    void searchSkipsTrashedNotes() {
        Note matching = new Note("Study Java", "Methods", user);
        Note other = new Note("Shopping", "Milk", user);
        Note trashed = new Note("Study later", "Arrays", user);
        trashed.setTrashed(true);
        when(notes.findByOwnerId(1L)).thenReturn(List.of(matching, other, trashed));

        // Search only returns active notes that contain the keyword.
        var results = service.list(user.getEmail(), "study", null);
        assertEquals(1, results.size());
        assertEquals("Study Java", results.getFirst().title());
    }

    @Test
    void anotherUsersNoteCannotBeRead() {
        when(notes.findByIdAndOwnerId(5L, 1L)).thenReturn(Optional.empty());
        // Check that the result matches the expected behavior.
        assertThrows(NoSuchElementException.class, () -> service.get(5L, user.getEmail()));
    }

    @Test
    void unknownStateIsRejected() {
        Note note = new Note("Study", "Java", user);
        when(notes.findByIdAndOwnerId(5L, 1L)).thenReturn(Optional.of(note));

        assertThrows(IllegalArgumentException.class,
                () -> service.setState(5L, "unknown", true, user.getEmail()));
        // Check that the result matches the expected behavior.
        verify(notes, never()).save(note);
    }
}
