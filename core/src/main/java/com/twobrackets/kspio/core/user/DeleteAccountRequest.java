package com.twobrackets.kspio.core.user;

import jakarta.validation.constraints.NotBlank;

/**
 * Request to delete a user account.
 */
public record DeleteAccountRequest(
        /** The user's current password for verification. */
        @NotBlank String currentPassword
) {
}
