/*
 * Reads and writes label data.
 * Spring Data creates the database queries used here.
 */
package com.bridgelabz.fundoonotes.repository;

import com.bridgelabz.fundoonotes.entity.Label;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

// Spring Data supplies the database methods for this type.
public interface LabelRepository extends JpaRepository<Label, Long> {
    List<Label> findByOwnerId(Long ownerId);
    Optional<Label> findByIdAndOwnerId(Long id, Long ownerId);
    boolean existsByOwnerIdAndNameIgnoreCase(Long ownerId, String name);
}
