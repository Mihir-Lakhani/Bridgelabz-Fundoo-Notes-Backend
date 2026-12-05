/*
 * Handles the label logic.
 * The controller calls these operations for this feature.
 */
package com.bridgelabz.fundoonotes.service;

import com.bridgelabz.fundoonotes.dto.LabelResponse;
import java.util.List;

// The implementation provides these operations.
public interface LabelService {
    LabelResponse create(String name, String email);
    List<LabelResponse> list(String email);
    void delete(Long id, String email);
}
