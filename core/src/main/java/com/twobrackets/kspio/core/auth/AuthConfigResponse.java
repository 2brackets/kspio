package com.twobrackets.kspio.core.auth;

/**
 * Authentication configuration response.
 */
public record AuthConfigResponse(
        /** The current authentication mode. */
        String mode
) {
}
