/*
 * Reads and writes account token data.
 * Spring Data creates the database queries used here.
 */
package com.bridgelabz.fundoonotes.repository;

import com.bridgelabz.fundoonotes.entity.AccountToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountTokenRepository extends JpaRepository<AccountToken, String> { }
