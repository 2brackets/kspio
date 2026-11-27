package com.twobrackets.kspio.core.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request to change a user's password.
 *
 * @param currentPassword the user's current password
 * @param newPassword the user's new password
 */
public record ChangePasswordRequest(
        @NotBlank
        String currentPassword,

        @NotBlank
        @Size(min = 6)
        String newPassword
) {
}
