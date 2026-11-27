package com.twobrackets.kspio.core.admin;

public record CreateUserResponse(
        AdminUserResponse user,
        String temporaryPassword
) {
}
