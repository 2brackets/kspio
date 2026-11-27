package com.twobrackets.kspio.core.admin;

import com.twobrackets.kspio.core.user.Role;

import java.time.Instant;
import java.util.UUID;

/**
 * Response containing administrative user information.
 *
 * @param id the user's unique identifier
 * @param email the user's email address
 * @param firstName the user's first name
 * @param lastName the user's last name
 * @param role the user's role
 * @param createdAt the timestamp when the user was created
 * @param lastLoginAt the timestamp of the user's last login
 */
public record AdminUserResponse(
        UUID id,
        String email,
        String firstName,
        String lastName,
        Role role,
        Instant createdAt,
        Instant lastLoginAt
) {
}
