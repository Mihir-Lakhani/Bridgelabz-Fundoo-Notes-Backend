/*
 * Handles the label logic.
 * It uses repositories and other services to do this work.
 */
package com.bridgelabz.fundoonotes.service.impl;

import com.bridgelabz.fundoonotes.service.LabelService;
import com.bridgelabz.fundoonotes.dto.LabelResponse;
import com.bridgelabz.fundoonotes.entity.AppUser;
import com.bridgelabz.fundoonotes.entity.Label;
import com.bridgelabz.fundoonotes.entity.Note;
import com.bridgelabz.fundoonotes.repository.LabelRepository;
import com.bridgelabz.fundoonotes.repository.NoteRepository;
import com.bridgelabz.fundoonotes.repository.UserRepository;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;

@Service
public class LabelServiceImpl implements LabelService {
    private final LabelRepository labels;
    private final NoteRepository notes;
    private final UserRepository users;

    // Connect label, note, and user data for label operations.
    public LabelServiceImpl(LabelRepository labels, NoteRepository notes, UserRepository users) {
        this.labels = labels;
        this.notes = notes;
        this.users = users;
    }

    // Find the user who owns this data.
    private AppUser owner(String email) {
        return users.findByEmail(email).orElseThrow(() -> new NoSuchElementException("User not found"));
    }

    @CacheEvict(cacheNames = "labels", key = "#email")
    @Override
    public LabelResponse create(String name, String email) {
        AppUser user = owner(email);
        String cleanName = name.trim();
        // Stop when this request is not valid.
        if (labels.existsByOwnerIdAndNameIgnoreCase(user.getId(), cleanName)) {
            throw new IllegalArgumentException("Label already exists");
        }
        return LabelResponse.from(labels.save(new Label(cleanName, user)));
    }

    @Cacheable(cacheNames = "labels", key = "#email")
    @Override
    // Read the items that belong to this user.
    public List<LabelResponse> list(String email) {
        return labels.findByOwnerId(owner(email).getId()).stream().map(LabelResponse::from).toList();
    }

    @CacheEvict(cacheNames = "labels", key = "#email")
    @Override
    public void delete(Long id, String email) {
        Long ownerId = owner(email).getId();
        Label label = labels.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new NoSuchElementException("Label not found"));
        // Work through each matching item.
        for (Note note : notes.findByOwnerId(ownerId)) {
            if (note.getLabels().removeIf(existing -> existing.getId().equals(id))) {
                notes.save(note);
            }
        }
        labels.delete(label);
    }
}
