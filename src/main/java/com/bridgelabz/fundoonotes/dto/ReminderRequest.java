/*
 * Carries reminder request data between the API and the app.
 * The API uses these fields in a request or response.
 */
package com.bridgelabz.fundoonotes.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

// These values are sent in an API request or response.
public record ReminderRequest(@NotNull @Future Instant reminderAt) { }
