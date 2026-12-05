/*
 * Carries register request data between the API and the app.
 * The API uses these fields in a request or response.
 */
package com.bridgelabz.fundoonotes.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// These values are sent in an API request or response.
public record RegisterRequest(@NotBlank String name, @Email @NotBlank String email,
                              @NotBlank @Size(min = 8) String password) { }
