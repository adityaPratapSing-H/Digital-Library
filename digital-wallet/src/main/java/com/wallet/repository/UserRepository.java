package com.wallet.repository;

import com.wallet.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Data access for User entities.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    // Finds a user by their unique email address.
    Optional<User> findByEmail(String email);

    // Checks whether an email is already registered.
    boolean existsByEmail(String email);
}
