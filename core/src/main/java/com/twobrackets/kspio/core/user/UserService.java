package com.twobrackets.kspio.core.user;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

/**
 * Service for user account management operations.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Constructor for UserService.
     *
     * @param userRepository the user repository
     * @param passwordEncoder the password encoder
     */
    public UserService(final UserRepository userRepository, final PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Updates a user's name.
     *
     * @param userId the user's unique identifier
     * @param firstName the new first name
     * @param lastName the new last name
     */
    public void updateName(final UUID userId, final String firstName, final String lastName) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));
        user.updateName(firstName, lastName);
        userRepository.save(user);
    }

    /**
     * Updates a user's email.
     *
     * @param userId the user's unique identifier
     * @param newEmail the new email address
     * @return true if email was updated successfully, false if email already exists for another user
     */
    public boolean updateEmail(final UUID userId, final String newEmail) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));
        String normalizedEmail = newEmail.trim().toLowerCase(Locale.ROOT);
        if (emailExistsForAnotherUser(normalizedEmail, userId)) {
            return false;
        }
        user.updateEmail(normalizedEmail);
        userRepository.save(user);
        return true;
    }

    /**
     * Checks if an email exists for another user.
     *
     * @param email the email address to check
     * @param userId the user ID to exclude from the search
     * @return true if the email exists for another user, false otherwise
     */
    public boolean emailExistsForAnotherUser(final String email, final UUID userId) {
        return userRepository.existsByEmailIgnoreCaseAndIdNot(
                email.trim(),
                userId);
    }

    /**
     * Changes a user's password.
     *
     * @param userId the user's unique identifier
     * @param currentPassword the current password
     * @param newPassword the new password
     * @return true if password was changed successfully, false if current password is incorrect
     */
    public boolean changePassword(final UUID userId, final String currentPassword, final String newPassword) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            return false;
        }
        user.updatePasswordHash(passwordEncoder.encode(newPassword));
        user.completePasswordChange();
        userRepository.save(user);
        return true;
    }

    /**
     * Deletes a user account.
     *
     * @param userId the user's unique identifier
     * @param currentPassword the user's current password for verification
     * @return the result of the deletion operation
     */
    @Transactional
    public DeleteAccountResult deleteAccount(final UUID userId, final String currentPassword) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            return DeleteAccountResult.INVALID_PASSWORD;
        }
        if (user.getRole() == Role.ADMIN
                && userRepository.countByRole(Role.ADMIN) <= 1) {
            return DeleteAccountResult.LAST_ADMIN;
        }
        userRepository.delete(user);
        return DeleteAccountResult.DELETED;
    }
}
