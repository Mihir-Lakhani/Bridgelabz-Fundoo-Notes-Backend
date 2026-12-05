/*
 * Handles the mail logic.
 * The controller calls these operations for this feature.
 */
package com.bridgelabz.fundoonotes.service;

public interface MailService {
    void send(String to, String subject, String body);
}
