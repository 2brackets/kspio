package com.twobrackets.kspio.core.user;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST controller for user account management operations.
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    /**
     * Constructor for UserController.
     *
     * @param userService the user service
     */
    public UserController(final UserService userService) {
        this.userService = userService;
    }

    /**
     * Updates the authenticated user's name.
     *
     * @param updateNameRequest the name update request
     * @param authentication the authentication object
     * @return a ResponseEntity with no content
     */
    @PatchMapping("/me")
    public ResponseEntity<Void> updateName(
            @RequestBody final UpdateNameRequest updateNameRequest,
            final Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        userService.updateName(
                userId,
                updateNameRequest.firstName(),
                updateNameRequest.lastName());
        return ResponseEntity.noContent().build();
    }

    /**
     * Updates the authenticated user's email.
     *
     * @param changeEmailRequest the email change request
     * @param authentication the authentication object
     * @return a ResponseEntity with no content on success, or conflict if email exists
     */
    @PatchMapping("/me/email")
    public ResponseEntity<Void> updateEmail(
            @Valid @RequestBody final ChangeEmailRequest changeEmailRequest,
            final Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        if (!userService.updateEmail(userId, changeEmailRequest.newEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.noContent().build();
    }

    /**
     * Changes the authenticated user's password.
     *
     * @param changePasswordRequest the password change request
     * @param authentication the authentication object
     * @param servletRequest the HTTP servlet request
     * @return a ResponseEntity with no content on success, or bad request if password is invalid
     */
    @PatchMapping("/me/password")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody final ChangePasswordRequest changePasswordRequest,
            final Authentication authentication,
            final HttpServletRequest servletRequest) {
        UUID userId = UUID.fromString(authentication.getName());

        if (!userService.changePassword(
                userId,
                changePasswordRequest.currentPassword(),
                changePasswordRequest.newPassword())) {
            return ResponseEntity.badRequest().build();
        }
        SecurityContextHolder.clearContext();
        var session = servletRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.noContent().build();
    }

    /**
     * Deletes the authenticated user's account.
     *
     * @param request the account deletion request
     * @param authentication the authentication object
     * @param servletRequest the HTTP servlet request
     * @return a ResponseEntity with no content on success, unauthorized if password is invalid,
     *         or conflict if user is the last admin
     */
    @PostMapping("/me/delete")
    public ResponseEntity<Void> deleteAccount(
            @Valid @RequestBody final DeleteAccountRequest request,
            final Authentication authentication,
            final HttpServletRequest servletRequest) {
        UUID userId = UUID.fromString(authentication.getName());
        DeleteAccountResult result =
                userService.deleteAccount(userId, request.currentPassword());
        if (result == DeleteAccountResult.INVALID_PASSWORD) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (result == DeleteAccountResult.LAST_ADMIN) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        SecurityContextHolder.clearContext();
        var session = servletRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.noContent().build();
    }
}
