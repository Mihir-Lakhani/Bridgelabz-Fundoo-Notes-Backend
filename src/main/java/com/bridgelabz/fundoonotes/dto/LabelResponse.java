/*
 * Carries label response data between the API and the app.
 * The API uses these fields in a request or response.
 */
package com.bridgelabz.fundoonotes.dto;

import com.bridgelabz.fundoonotes.entity.Label;
import java.io.Serializable;

// These values are sent in an API request or response.
public record LabelResponse(Long id, String name) implements Serializable {
    public static LabelResponse from(Label label) {
        return new LabelResponse(label.getId(), label.getName());
    }
}
