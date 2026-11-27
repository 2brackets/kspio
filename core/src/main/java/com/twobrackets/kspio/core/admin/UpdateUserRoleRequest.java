package com.twobrackets.kspio.core.admin;

import com.twobrackets.kspio.core.user.Role;
import jakarta.validation.constraints.NotNull;

/**
 * Request to update a user's role.
 */
public record UpdateUserRoleRequest(
        /** The new role for the user. */
        @NotNull
        Role role
) {
}
