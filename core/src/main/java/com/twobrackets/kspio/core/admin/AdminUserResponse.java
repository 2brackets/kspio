package com.twobrackets.kspio.core.admin;

import com.twobrackets.kspio.core.user.Role;

import java.time.Instant;
import java.util.UUID;

/**
 * Response containing administrative user information.
 */
public record AdminUserResponse(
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
        /** The timestamp of the user's last login. */
        Instant lastLoginAt
) {
}
