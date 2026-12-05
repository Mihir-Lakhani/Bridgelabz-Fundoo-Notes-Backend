/*
 * Handles the note logic.
 * It uses repositories and other services to do this work.
 */
package com.bridgelabz.fundoonotes.service.impl;

import com.bridgelabz.fundoonotes.service.NoteService;
import com.bridgelabz.fundoonotes.dto.NoteRequest;
import com.bridgelabz.fundoonotes.dto.NoteResponse;
import com.bridgelabz.fundoonotes.entity.AppUser;
import com.bridgelabz.fundoonotes.entity.Note;
import com.bridgelabz.fundoonotes.entity.Label;
import com.bridgelabz.fundoonotes.repository.LabelRepository;
import com.bridgelabz.fundoonotes.repository.NoteRepository;
import com.bridgelabz.fundoonotes.repository.UserRepository;
import java.util.List;
import java.util.NoSuchElementException;
import java.time.Instant;
import org.springframework.stereotype.Service;

@Service
public class NoteServiceImpl implements NoteService {
    private final NoteRepository notes;
    private final UserRepository users;
    private final LabelRepository labels;

    // Connect note, user, and label data for note operations.
    public NoteServiceImpl(NoteRepository notes, UserRepository users, LabelRepository labels) {
        this.notes = notes;
        this.users = users;
        this.labels = labels;
    }

    // Find the user who owns this data.
    private AppUser owner(String email) {
        return users.findByEmail(email).orElseThrow(() -> new NoSuchElementException("User not found"));
    }

    private Note ownedNote(Long id, String email) {
        return notes.findByIdAndOwnerId(id, owner(email).getId())
                .orElseThrow(() -> new NoSuchElementException("Note not found"));
    }

    @Override
    // Create a new item for the signed-in user.
    public NoteResponse create(NoteRequest request, String email) {
        Note note = new Note(request.title(), request.description(), owner(email));
        return NoteResponse.from(notes.save(note));
    }

    @Override
    public List<NoteResponse> list(String email, String search, String label) {
        return notes.findByOwnerId(owner(email).getId()).stream()
                .filter(note -> !note.isTrashed())
                .filter(note -> search == null || search.isBlank()
                        || note.getTitle().toLowerCase().contains(search.toLowerCase())
                        || (note.getDescription() != null
                        && note.getDescription().toLowerCase().contains(search.toLowerCase())))
                .filter(note -> label == null || note.getLabels().stream()
                        .anyMatch(item -> item.getName().equalsIgnoreCase(label)))
                .map(NoteResponse::from).toList();
    }

    @Override
    // Find and return the requested item.
    public NoteResponse get(Long id, String email) {
        Note note = ownedNote(id, email);
        if (note.isTrashed()) throw new NoSuchElementException("Note not found");
        return NoteResponse.from(note);
    }

    @Override
    // Save changes only for an active note owned by this user.
    public NoteResponse update(Long id, NoteRequest request, String email) {
        Note note = ownedNote(id, email);
        // A note in Trash cannot be changed here.
        if (note.isTrashed()) throw new NoSuchElementException("Note not found");
        note.setTitle(request.title());
        note.setDescription(request.description());
        return NoteResponse.from(notes.save(note));
    }

    @Override
    // Move the note to Trash rather than deleting it immediately.
    public void delete(Long id, String email) {
        setState(id, "trash", true, email);
    }

    @Override
    // List notes currently in Trash.
    public List<NoteResponse> trash(String email) {
        return notes.findByOwnerId(owner(email).getId()).stream()
                .filter(Note::isTrashed).map(NoteResponse::from).toList();
    }

    @Override
    public NoteResponse setState(Long id, String state, boolean enabled, String email) {
        Note note = ownedNote(id, email);
        // Choose the action requested by the caller.
        switch (state) {
            case "pin" -> note.setPinned(enabled);
            case "archive" -> note.setArchived(enabled);
            case "trash" -> note.setTrashed(enabled);
            default -> throw new IllegalArgumentException("Unknown note state");
        }
        return NoteResponse.from(notes.save(note));
    }

    @Override
    // Delete a note only after it reaches Trash.
    public void deletePermanently(Long id, String email) {
        Note note = ownedNote(id, email);
        if (!note.isTrashed()) throw new IllegalArgumentException("Move the note to trash first");
        notes.delete(note);
    }

    @Override
    // Attach a label that belongs to the same user.
    public NoteResponse addLabel(Long noteId, Long labelId, String email) {
        Note note = ownedNote(noteId, email);
        Label label = labels.findByIdAndOwnerId(labelId, owner(email).getId())
                .orElseThrow(() -> new NoSuchElementException("Label not found"));
        note.getLabels().add(label);
        // Save the note and return its new state.
        return NoteResponse.from(notes.save(note));
    }

    @Override
    public NoteResponse removeLabel(Long noteId, Long labelId, String email) {
        Note note = ownedNote(noteId, email);
        note.getLabels().removeIf(label -> label.getId().equals(labelId));
        return NoteResponse.from(notes.save(note));
    }

    @Override
    // Save a new reminder time for this note.
    public NoteResponse setReminder(Long id, Instant reminderAt, String email) {
        Note note = ownedNote(id, email);
        if (note.isTrashed()) throw new IllegalArgumentException("Restore the note before setting a reminder");
        note.setReminderAt(reminderAt);
        return NoteResponse.from(notes.save(note));
    }

    @Override
    // Clear the reminder from this note.
    public NoteResponse removeReminder(Long id, String email) {
        Note note = ownedNote(id, email);
        note.setReminderAt(null);
        return NoteResponse.from(notes.save(note));
    }
}
