/*
 * Handles the account logic.
 * It uses repositories and other services to do this work.
 */
package com.bridgelabz.fundoonotes.service.impl;

import com.bridgelabz.fundoonotes.service.AccountService;
import com.bridgelabz.fundoonotes.service.MailService;
import com.bridgelabz.fundoonotes.entity.AccountToken;
import com.bridgelabz.fundoonotes.entity.AppUser;
import com.bridgelabz.fundoonotes.repository.AccountTokenRepository;
import com.bridgelabz.fundoonotes.repository.UserRepository;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AccountServiceImpl implements AccountService {
    private final AccountTokenRepository tokens;
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final MailService mail;
    private final String frontendUrl;

    // Connect token handling to the database and mail service.
    public AccountServiceImpl(AccountTokenRepository tokens, UserRepository users,
                          PasswordEncoder passwordEncoder, MailService mail,
                          @Value("${fundoo.frontend.url:http://localhost:5173}") String frontendUrl) {
        this.tokens = tokens;
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.mail = mail;
        this.frontendUrl = frontendUrl;
    }

    @Override
    // Create a verification link and email it to the user.
    public void sendVerification(AppUser user) {
        String token = issue(user, AccountToken.Purpose.VERIFY);
        String link = frontendUrl + "/verify?token=" + token;
        mail.send(user.getEmail(), "Verify your Fundoo Notes email",
                "Open this link within 15 minutes to verify your email:\n" + link);
    }

    @Transactional
    @Override
    // Send another link only for an unverified account.
    public void resendVerification(String email) {
        users.findByEmail(email).filter(user -> !user.isVerified()).ifPresent(this::sendVerification);
    }

    @Transactional
    @Override
    public void verify(String value) {
        AccountToken token = validToken(value, AccountToken.Purpose.VERIFY);
        AppUser user = token.getUser();
        user.setVerified(true);
        users.save(user);
        tokens.delete(token);
    }

    @Override
    // Email a reset token when the account exists.
    public void forgotPassword(String email) {
        users.findByEmail(email).ifPresent(user -> {
            String token = issue(user, AccountToken.Purpose.RESET);
            mail.send(email, "Reset your password", "Password reset token: " + token);
        });
    }

    @Transactional
    @Override
    // Save a new password after checking the reset token.
    public void resetPassword(String value, String newPassword) {
        AccountToken token = validToken(value, AccountToken.Purpose.RESET);
        AppUser user = token.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        users.save(user);
        tokens.delete(token);
    }

    // Create a short-lived token for this account action.
    private String issue(AppUser user, AccountToken.Purpose purpose) {
        String value = UUID.randomUUID().toString();
        tokens.save(new AccountToken(value, purpose, Instant.now().plus(15, ChronoUnit.MINUTES), user));
        return value;
    }

    private AccountToken validToken(String value, AccountToken.Purpose purpose) {
        AccountToken token = tokens.findById(value)
                .orElseThrow(() -> new IllegalArgumentException("Invalid token"));
        // The token must match this action and still be valid.
        if (token.getPurpose() != purpose || !token.getExpiresAt().isAfter(Instant.now())) {
            throw new IllegalArgumentException("Invalid or expired token");
        }
        return token;
    }
}
