package com.twobrackets.kspio.core.admin;

import com.twobrackets.kspio.core.user.Role;
import jakarta.validation.constraints.NotNull;

/**
 * Request to update a user's role.
 *
 * @param role the new role for the user
 */
public record UpdateUserRoleRequest(
        @NotNull
        Role role
) {
}
