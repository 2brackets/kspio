package com.twobrackets.kspio.core.admin;

import com.twobrackets.kspio.core.user.Role;

import java.time.Instant;
import java.util.UUID;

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
