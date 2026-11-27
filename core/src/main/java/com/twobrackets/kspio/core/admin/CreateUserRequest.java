package com.twobrackets.kspio.core.admin;

import com.twobrackets.kspio.core.user.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request to create a new user.
 *
 * @param email the user's email address
 * @param firstName the user's first name
 * @param lastName the user's last name
 * @param role the user's role
 */
public record CreateUserRequest(
        @NotBlank
        @Email
        @Size(max = 320)
        String email,
        @Size(max = 255)
        String firstName,
        @Size(max = 255)
        String lastName,
        @NotNull
        Role role
) {
}
