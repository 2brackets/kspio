package com.twobrackets.kspio.core.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request to change a user's password.
 */
public record ChangePasswordRequest(
        /** The user's current password. */
        @NotBlank
        String currentPassword,
        /** The user's new password. */
        @NotBlank
        @Size(min = 6)
        String newPassword
) {
}
