/*
 * Carries note request data between the API and the app.
 * The API uses these fields in a request or response.
 */
package com.bridgelabz.fundoonotes.dto;

import jakarta.validation.constraints.NotBlank;

public record NoteRequest(@NotBlank String title, String description) { }
