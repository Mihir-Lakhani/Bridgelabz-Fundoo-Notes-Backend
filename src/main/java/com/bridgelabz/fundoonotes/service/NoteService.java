/*
 * Handles the note logic.
 * The controller calls these operations for this feature.
 */
package com.bridgelabz.fundoonotes.service;

import com.bridgelabz.fundoonotes.dto.NoteRequest;
import com.bridgelabz.fundoonotes.dto.NoteResponse;
import java.time.Instant;
import java.util.List;

// The implementation provides these operations.
public interface NoteService {
    NoteResponse create(NoteRequest request, String email);
    List<NoteResponse> list(String email, String search, String label);
    NoteResponse get(Long id, String email);
    NoteResponse update(Long id, NoteRequest request, String email);
    void delete(Long id, String email);
    List<NoteResponse> trash(String email);
    NoteResponse setState(Long id, String state, boolean enabled, String email);
    void deletePermanently(Long id, String email);
    NoteResponse addLabel(Long noteId, Long labelId, String email);
    NoteResponse removeLabel(Long noteId, Long labelId, String email);
    NoteResponse setReminder(Long id, Instant reminderAt, String email);
    NoteResponse removeReminder(Long id, String email);
}
