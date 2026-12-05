/*
 * Checks the main behavior of note controller.
 * JUnit checks the result for the given inputs.
 */
package com.bridgelabz.fundoonotes.controller;

import com.bridgelabz.fundoonotes.dto.NoteRequest;
import com.bridgelabz.fundoonotes.dto.NoteResponse;
import com.bridgelabz.fundoonotes.service.NoteService;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Tests that the note controller passes the signed-in user's email to its service. */
class NoteControllerTest {
    private final NoteService service = mock(NoteService.class);
    private final NoteController controller = new NoteController(service);
    private final Jwt jwt = mock(Jwt.class);

    @Test
    void createUsesJwtSubjectAndReturnsCreated() {
        when(jwt.getSubject()).thenReturn("mihir@example.com");
        NoteRequest request = new NoteRequest("Study", "Java");
        NoteResponse note = new NoteResponse(1L, "Study", "Java", false, false, false,
                Set.of(), null);
        when(service.create(request, "mihir@example.com")).thenReturn(note);

        var response = controller.create(request, jwt);

        // Check that the result matches the expected behavior.
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(note, response.getBody());
    }

    @Test
    void deleteUsesJwtSubject() {
        when(jwt.getSubject()).thenReturn("mihir@example.com");

        var response = controller.delete(5L, jwt);

        // Check that the result matches the expected behavior.
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(service).delete(5L, "mihir@example.com");
    }
}
