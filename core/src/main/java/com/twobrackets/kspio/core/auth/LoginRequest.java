package com.twobrackets.kspio.core.auth;

/**
 * Login request with email and password credentials.
 *
 * @param email the user's email address
 * @param password the user's password
 */
public record LoginRequest(String email, String password) {
}
