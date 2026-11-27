package com.twobrackets.kspio.core.admin;

import com.twobrackets.kspio.core.user.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request to create a new user.
 */
public record CreateUserRequest(
        /** The user's email address. */
        @NotBlank
        @Email
        @Size(max = 320)
        String email,
        /** The user's first name. */
        @Size(max = 255)
        String firstName,
        /** The user's last name. */
        @Size(max = 255)
        String lastName,
        /** The user's role. */
        @NotNull
        Role role
) {
}
