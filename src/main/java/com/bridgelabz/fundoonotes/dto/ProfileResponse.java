/*
 * Carries profile response data between the API and the app.
 * The API uses these fields in a request or response.
 */
package com.bridgelabz.fundoonotes.dto;

// These values are sent in an API request or response.
public record ProfileResponse(Long id, String name, String email, boolean verified) { }
