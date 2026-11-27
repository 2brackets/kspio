package com.twobrackets.kspio.core.auth;

import com.twobrackets.kspio.core.user.Role;

import java.time.Instant;
import java.util.UUID;

/**
 * Login response containing authenticated user information.
 *
 * @param id the user's unique identifier
 * @param email the user's email address
 * @param firstName the user's first name
 * @param lastName the user's last name
 * @param role the user's role
 * @param createdAt the timestamp when the user was created
 * @param mustChangePassword whether the user must change password on next login
 */
public record LoginResponse(
        UUID id,
        String email,
        String firstName,
        String lastName,
        Role role,
        Instant createdAt,
        boolean mustChangePassword
) {
}
