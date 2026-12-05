/*
 * Checks that label requests use the signed-in user's email.
 * JUnit checks the result for the given inputs.
 */
package com.bridgelabz.fundoonotes.controller;

import com.bridgelabz.fundoonotes.dto.LabelRequest;
import com.bridgelabz.fundoonotes.dto.LabelResponse;
import com.bridgelabz.fundoonotes.service.LabelService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LabelControllerTest {
    private final LabelService service = mock(LabelService.class);
    private final LabelController controller = new LabelController(service);
    private final Jwt jwt = mock(Jwt.class);

    @Test
    void createPassesTheCurrentEmail() {
        when(jwt.getSubject()).thenReturn("mihir@example.com");
        when(service.create("Work", "mihir@example.com")).thenReturn(new LabelResponse(2L, "Work"));

        var response = controller.create(new LabelRequest("Work"), jwt);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("Work", response.getBody().name());
    }

    @Test
    void deletePassesTheCurrentEmail() {
        when(jwt.getSubject()).thenReturn("mihir@example.com");

        // The controller must never delete another user's label.
        assertEquals(HttpStatus.NO_CONTENT, controller.delete(2L, jwt).getStatusCode());
        verify(service).delete(2L, "mihir@example.com");
    }
}
