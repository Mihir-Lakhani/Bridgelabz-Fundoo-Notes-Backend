/*
 * Handles the user logic.
 * The controller calls these operations for this feature.
 */
package com.bridgelabz.fundoonotes.service;

import com.bridgelabz.fundoonotes.dto.ProfileResponse;

// The implementation provides these operations.
public interface UserService {
    ProfileResponse profile(String email);
    ProfileResponse updateName(String email, String name);
}
