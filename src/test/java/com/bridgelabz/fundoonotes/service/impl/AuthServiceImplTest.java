/*
 * Checks the main behavior of auth service impl.
 * JUnit checks the result for the given inputs.
 */
package com.bridgelabz.fundoonotes.service.impl;

import com.bridgelabz.fundoonotes.dto.LoginRequest;
import com.bridgelabz.fundoonotes.dto.RegisterRequest;
import com.bridgelabz.fundoonotes.entity.AppUser;
import com.bridgelabz.fundoonotes.repository.UserRepository;
import com.bridgelabz.fundoonotes.service.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Tests registration and login without storing a real user. */
class AuthServiceImplTest {
    private final UserRepository users = mock(UserRepository.class);
    private final org.springframework.security.crypto.password.PasswordEncoder encoder =
            mock(org.springframework.security.crypto.password.PasswordEncoder.class);
    private final AuthenticationManager authentication = mock(AuthenticationManager.class);
    private final JwtEncoder jwtEncoder = mock(JwtEncoder.class);
    private final AccountService accounts = mock(AccountService.class);
    private final AuthServiceImpl service =
            new AuthServiceImpl(users, encoder, authentication, jwtEncoder, accounts);

    @Test
    void registrationEncodesPasswordAndSendsVerification() {
        when(encoder.encode("password123")).thenReturn("stored-hash");
        when(users.save(any(AppUser.class))).thenAnswer(call -> {
            AppUser user = call.getArgument(0);
            ReflectionTestUtils.setField(user, "id", 7L);
            // Return the value produced by this step.
            return user;
        });

        Long id = service.register(new RegisterRequest("Mihir", "mihir@example.com", "password123"));

        assertEquals(7L, id);
        verify(users).save(argThat(user -> user.getPassword().equals("stored-hash")));
        verify(accounts).sendVerification(any(AppUser.class));
    }

    @Test
    void duplicateEmailIsRejectedBeforeSaving() {
        when(users.existsByEmail("mihir@example.com")).thenReturn(true);

        // Check that the result matches the expected behavior.
        assertThrows(IllegalArgumentException.class,
                () -> service.register(new RegisterRequest("Mihir", "mihir@example.com", "password123")));
        verify(users, never()).save(any());
    }

    @Test
    void loginUsesAuthenticationManagerBeforeReturningToken() {
        Jwt jwt = mock(Jwt.class);
        when(jwt.getTokenValue()).thenReturn("signed-token");
        when(jwtEncoder.encode(any())).thenReturn(jwt);

        String token = service.login(new LoginRequest("mihir@example.com", "password123"));

        // Check that the result matches the expected behavior.
        assertEquals("signed-token", token);
        verify(authentication).authenticate(any());
    }
}
