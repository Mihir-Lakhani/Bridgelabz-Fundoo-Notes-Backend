/*
 * Carries update profile request data between the API and the app.
 * The API uses these fields in a request or response.
 */
package com.bridgelabz.fundoonotes.dto;

import jakarta.validation.constraints.NotBlank;

// These values are sent in an API request or response.
public record UpdateProfileRequest(@NotBlank String name) { }
