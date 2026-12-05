/*
 * Carries profile response data between the API and the app.
 * The API uses these fields in a request or response.
 */
package com.bridgelabz.fundoonotes.dto;

public record ProfileResponse(Long id, String name, String email, boolean verified) { }
