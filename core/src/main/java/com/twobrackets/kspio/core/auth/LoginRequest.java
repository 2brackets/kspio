package com.twobrackets.kspio.core.auth;

/**
 * Login request with email and password credentials.
 */
public record LoginRequest(
        /** The user's email address. */
        String email,
        /** The user's password. */
        String password
) {
}
