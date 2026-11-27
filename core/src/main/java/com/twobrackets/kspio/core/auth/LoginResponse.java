package com.twobrackets.kspio.core.auth;

import com.twobrackets.kspio.core.user.Role;

import java.time.Instant;
import java.util.UUID;

/**
 * Login response containing authenticated user information.
 */
public record LoginResponse(
        /** The user's unique identifier. */
        UUID id,
        /** The user's email address. */
        String email,
        /** The user's first name. */
        String firstName,
        /** The user's last name. */
        String lastName,
        /** The user's role. */
        Role role,
        /** The timestamp when the user was created. */
        Instant createdAt,
        /** Whether the user must change password on next login. */
        boolean mustChangePassword
) {
}
