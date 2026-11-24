package com.twobrackets.kspio.core.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangeEmailRequest(
        @NotBlank
        @Email
        @Size(max = 320)
        String newEmail
) {
}
