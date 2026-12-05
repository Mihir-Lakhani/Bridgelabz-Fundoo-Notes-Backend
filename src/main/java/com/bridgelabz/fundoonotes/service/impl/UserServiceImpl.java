/*
 * Handles the user logic.
 * It uses repositories and other services to do this work.
 */
package com.bridgelabz.fundoonotes.service.impl;

import com.bridgelabz.fundoonotes.service.UserService;
import com.bridgelabz.fundoonotes.dto.ProfileResponse;
import com.bridgelabz.fundoonotes.entity.AppUser;
import com.bridgelabz.fundoonotes.repository.UserRepository;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository users;

    public UserServiceImpl(UserRepository users) {
        this.users = users;
    }

    @Override
    // Read the current user's profile.
    public ProfileResponse profile(String email) {
        return response(findUser(email));
    }

    @Override
    public ProfileResponse updateName(String email, String name) {
        AppUser user = findUser(email);
        user.setName(name);
        // Return the value produced by this step.
        return response(users.save(user));
    }

    private AppUser findUser(String email) {
        return users.findByEmail(email).orElseThrow(() -> new NoSuchElementException("User not found"));
    }

    private ProfileResponse response(AppUser user) {
        return new ProfileResponse(user.getId(), user.getName(), user.getEmail(), user.isVerified());
    }
}
