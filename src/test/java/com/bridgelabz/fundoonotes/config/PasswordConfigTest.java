/*
 * Checks the main behavior of password config.
 * JUnit checks the result for the given inputs.
 */
package com.bridgelabz.fundoonotes.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Checks that passwords are stored as hashes and can be verified later. */
class PasswordConfigTest {
    @Test
    void encoderHashesAndMatchesPassword() {
        var encoder = new PasswordConfig().passwordEncoder();
        String hash = encoder.encode("password123");

        assertNotEquals("password123", hash);
        assertTrue(encoder.matches("password123", hash));
        // Check that the result matches the expected behavior.
        assertFalse(encoder.matches("wrong", hash));
    }
}
