package com.twobrackets.kspio.core.user;

/**
 * Request to update a user's name.
 *
 * @param firstName the new first name
 * @param lastName the new last name
 */
public record UpdateNameRequest(
        String firstName,
        String lastName
) {
}
