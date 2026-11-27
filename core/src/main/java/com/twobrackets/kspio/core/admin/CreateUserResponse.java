package com.twobrackets.kspio.core.admin;

/**
 * Response containing created user information and temporary password.
 *
 * @param user the created user information
 * @param temporaryPassword the temporary password for the user
 */
public record CreateUserResponse(
        AdminUserResponse user,
        String temporaryPassword
) {
}
