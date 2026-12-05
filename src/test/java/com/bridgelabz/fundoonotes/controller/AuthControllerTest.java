/*
 * Checks the main behavior of auth controller.
 * JUnit checks the result for the given inputs.
 */
package com.bridgelabz.fundoonotes.controller;

import com.bridgelabz.fundoonotes.dto.LoginRequest;
import com.bridgelabz.fundoonotes.dto.RegisterRequest;
import com.bridgelabz.fundoonotes.dto.TokenRequest;
import com.bridgelabz.fundoonotes.service.AccountService;
import com.bridgelabz.fundoonotes.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Tests the small HTTP response decisions in the auth controller. */
class AuthControllerTest {
    private final AuthService auth = mock(AuthService.class);
    private final AccountService accounts = mock(AccountService.class);
    private final AuthController controller = new AuthController(auth, accounts);

    @Test
    void registrationReturnsCreatedId() {
        RegisterRequest request = new RegisterRequest("Mihir", "mihir@example.com", "password123");
        when(auth.register(request)).thenReturn(3L);

        var response = controller.register(request);

        // Check that the result matches the expected behavior.
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(3L, response.getBody().get("id"));
    }

    @Test
    void loginReturnsAccessToken() {
        LoginRequest request = new LoginRequest("mihir@example.com", "password123");
        when(auth.login(request)).thenReturn("signed-token");
        // Check that the result matches the expected behavior.
        assertEquals("signed-token", controller.login(request).get("token"));
    }

    @Test
    void verificationPassesTokenToService() {
        var response = controller.verify(new TokenRequest("email-token"));
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(accounts).verify("email-token");
    }
}
