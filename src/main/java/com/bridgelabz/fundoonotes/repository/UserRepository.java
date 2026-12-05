/*
 * Reads and writes user data.
 * Spring Data creates the database queries used here.
 */
package com.bridgelabz.fundoonotes.repository;

import com.bridgelabz.fundoonotes.entity.AppUser;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

// Spring Data supplies the database methods for this type.
public interface UserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmail(String email);
    boolean existsByEmail(String email);
}
