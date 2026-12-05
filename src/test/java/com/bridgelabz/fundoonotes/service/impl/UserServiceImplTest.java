/*
 * Checks the main behavior of user service impl.
 * JUnit checks the result for the given inputs.
 */
package com.bridgelabz.fundoonotes.service.impl;

import com.bridgelabz.fundoonotes.entity.AppUser;
import com.bridgelabz.fundoonotes.repository.UserRepository;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Tests profile reading and name updates. */
class UserServiceImplTest {
    private final UserRepository users = mock(UserRepository.class);
    private final UserServiceImpl service = new UserServiceImpl(users);

    @Test
    void updatesNameWithoutChangingEmail() {
        AppUser user = new AppUser("Old name", "mihir@example.com", "hash");
        when(users.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(users.save(user)).thenReturn(user);

        var profile = service.updateName(user.getEmail(), "New name");

        // Check that the result matches the expected behavior.
        assertEquals("New name", profile.name());
        assertEquals("mihir@example.com", profile.email());
        verify(users).save(user);
    }

    @Test
    void missingProfileIsReported() {
        when(users.findByEmail("missing@example.com")).thenReturn(Optional.empty());
        // Check that the result matches the expected behavior.
        assertThrows(NoSuchElementException.class, () -> service.profile("missing@example.com"));
    }
}
