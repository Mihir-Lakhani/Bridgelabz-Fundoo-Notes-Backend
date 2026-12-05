/*
 * Handles the auth logic.
 * The controller calls these operations for this feature.
 */
package com.bridgelabz.fundoonotes.service;

import com.bridgelabz.fundoonotes.dto.LoginRequest;
import com.bridgelabz.fundoonotes.dto.RegisterRequest;

// The implementation provides these operations.
public interface AuthService {
    Long register(RegisterRequest request);
    String login(LoginRequest request);
}
