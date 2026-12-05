/*
 * Handles the account logic.
 * The controller calls these operations for this feature.
 */
package com.bridgelabz.fundoonotes.service;

import com.bridgelabz.fundoonotes.entity.AppUser;

// The implementation provides these operations.
public interface AccountService {
    void sendVerification(AppUser user);
    void resendVerification(String email);
    void verify(String value);
    void forgotPassword(String email);
    void resetPassword(String value, String newPassword);
}
