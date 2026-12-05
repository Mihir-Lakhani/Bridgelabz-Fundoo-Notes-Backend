/*
 * Checks the main behavior of label service impl.
 * JUnit checks the result for the given inputs.
 */
package com.bridgelabz.fundoonotes.service.impl;

import com.bridgelabz.fundoonotes.entity.AppUser;
import com.bridgelabz.fundoonotes.entity.Label;
import com.bridgelabz.fundoonotes.repository.LabelRepository;
import com.bridgelabz.fundoonotes.repository.NoteRepository;
import com.bridgelabz.fundoonotes.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Tests duplicate checks and trimming when a label is created. */
class LabelServiceImplTest {
    private final LabelRepository labels = mock(LabelRepository.class);
    private final NoteRepository notes = mock(NoteRepository.class);
    private final UserRepository users = mock(UserRepository.class);
    private final LabelServiceImpl service = new LabelServiceImpl(labels, notes, users);

    @BeforeEach
    void setUp() {
        AppUser owner = new AppUser("Mihir", "mihir@example.com", "hash");
        ReflectionTestUtils.setField(owner, "id", 1L);
        when(users.findByEmail(owner.getEmail())).thenReturn(Optional.of(owner));
        when(labels.save(any(Label.class))).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    void trimsLabelBeforeSaving() {
        var result = service.create("  Work  ", "mihir@example.com");

        // Check that the result matches the expected behavior.
        assertEquals("Work", result.name());
        verify(labels).save(argThat(label -> label.getName().equals("Work")));
    }

    @Test
    void duplicateLabelIsRejected() {
        when(labels.existsByOwnerIdAndNameIgnoreCase(1L, "Work")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.create(" Work ", "mihir@example.com"));
        // Check that the result matches the expected behavior.
        verify(labels, never()).save(any());
    }
}
