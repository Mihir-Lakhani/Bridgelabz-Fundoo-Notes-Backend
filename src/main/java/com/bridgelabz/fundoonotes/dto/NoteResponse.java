/*
 * Carries note response data between the API and the app.
 * The API uses these fields in a request or response.
 */
package com.bridgelabz.fundoonotes.dto;

import com.bridgelabz.fundoonotes.entity.Note;
import com.bridgelabz.fundoonotes.entity.Label;
import java.util.Set;
import java.time.Instant;
import java.util.stream.Collectors;

// These values are sent in an API request or response.
public record NoteResponse(Long id, String title, String description,
                           boolean pinned, boolean archived, boolean trashed,
                           Set<String> labels, Instant reminderAt) {
    public static NoteResponse from(Note note) {
        return new NoteResponse(note.getId(), note.getTitle(), note.getDescription(),
                note.isPinned(), note.isArchived(), note.isTrashed(),
                note.getLabels().stream().map(Label::getName).collect(Collectors.toSet()),
                note.isReminderSent() ? null : note.getReminderAt());
    }
}
