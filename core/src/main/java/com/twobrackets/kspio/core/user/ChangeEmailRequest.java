package com.twobrackets.kspio.core.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request to change a user's email address.
 */
public record ChangeEmailRequest(
        /** The new email address. */
        @NotBlank
        @Email
        @Size(max = 320)
        String newEmail
) {
}
