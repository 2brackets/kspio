package com.twobrackets.kspio.core.auth;

import com.twobrackets.kspio.core.user.Role;

import java.time.Instant;
import java.util.UUID;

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
