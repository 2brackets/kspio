package com.twobrackets.kspio.core.user;

import jakarta.validation.constraints.NotBlank;

/**
 * Request to delete a user account.
 *
 * @param currentPassword the user's current password for verification
 */
public record DeleteAccountRequest(
        @NotBlank String currentPassword
) {
}
