/*
 * Checks the main behavior of account service impl.
 * JUnit checks the result for the given inputs.
 */
package com.bridgelabz.fundoonotes.service.impl;

import com.bridgelabz.fundoonotes.entity.AccountToken;
import com.bridgelabz.fundoonotes.entity.AppUser;
import com.bridgelabz.fundoonotes.repository.AccountTokenRepository;
import com.bridgelabz.fundoonotes.repository.UserRepository;
import com.bridgelabz.fundoonotes.service.MailService;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Tests verification and password reset token rules. */
class AccountServiceImplTest {
    private final AccountTokenRepository tokens = mock(AccountTokenRepository.class);
    private final UserRepository users = mock(UserRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final MailService mail = mock(MailService.class);
    private final AccountServiceImpl service =
            new AccountServiceImpl(tokens, users, encoder, mail, "http://localhost:5173");
    private final AppUser user = new AppUser("Mihir", "mihir@example.com", "old-hash");

    @Test
    void verificationMarksUserAndUsesTokenOnce() {
        AccountToken token = new AccountToken("valid", AccountToken.Purpose.VERIFY,
                Instant.now().plusSeconds(300), user);
        when(tokens.findById("valid")).thenReturn(Optional.of(token));

        service.verify("valid");

        // Check that the result matches the expected behavior.
        assertTrue(user.isVerified());
        verify(users).save(user);
        verify(tokens).delete(token);
    }

    @Test
    void expiredTokenIsRejected() {
        AccountToken token = new AccountToken("expired", AccountToken.Purpose.VERIFY,
                Instant.now().minusSeconds(1), user);
        when(tokens.findById("expired")).thenReturn(Optional.of(token));

        // Check that the result matches the expected behavior.
        assertThrows(IllegalArgumentException.class, () -> service.verify("expired"));
        verify(users, never()).save(any());
    }

    @Test
    void resetPasswordStoresEncodedPassword() {
        AccountToken token = new AccountToken("reset", AccountToken.Purpose.RESET,
                Instant.now().plusSeconds(300), user);
        when(tokens.findById("reset")).thenReturn(Optional.of(token));
        when(encoder.encode("new-password")).thenReturn("new-hash");

        service.resetPassword("reset", "new-password");

        // Check that the result matches the expected behavior.
        assertEquals("new-hash", user.getPassword());
        verify(tokens).delete(token);
    }
}
