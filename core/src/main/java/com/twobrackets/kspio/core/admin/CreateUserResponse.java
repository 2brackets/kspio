package com.twobrackets.kspio.core.admin;

/**
 * Response containing created user information and temporary password.
 */
public record CreateUserResponse(
        /** The created user information. */
        AdminUserResponse user,
        /** The temporary password for the user. */
        String temporaryPassword
) {
}
