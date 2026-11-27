package com.twobrackets.kspio.core.user;

/**
 * Request to update a user's name.
 */
public record UpdateNameRequest(
        /** The new first name. */
        String firstName,
        /** The new last name. */
        String lastName
) {
}
