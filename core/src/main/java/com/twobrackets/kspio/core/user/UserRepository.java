package com.twobrackets.kspio.core.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for UserEntity persistence operations.
 */
public interface UserRepository extends JpaRepository<UserEntity, UUID> {

    /**
     * Finds a user by email address (case-insensitive).
     *
     * @param email the email address to search for
     * @return an Optional containing the user if found
     */
    Optional<UserEntity> findByEmailIgnoreCase(String email);

    /**
     * Checks if an email exists for a different user.
     *
     * @param email the email address to check
     * @param id the user ID to exclude from the search
     * @return true if the email exists for another user, false otherwise
     */
    boolean existsByEmailIgnoreCaseAndIdNot(String email, UUID id);

    /**
     * Counts users by role.
     *
     * @param role the role to count
     * @return the number of users with the specified role
     */
    long countByRole(Role role);

    /**
     * Finds all users by role.
     *
     * @param role the role to filter by
     * @return a list of users with the specified role
     */
    List<UserEntity> findAllByRole(Role role);
}
