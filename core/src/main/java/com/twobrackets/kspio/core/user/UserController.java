package com.twobrackets.kspio.core.user;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PatchMapping("/me")
    public ResponseEntity<Void> updateName(
            @RequestBody UpdateNameRequest updateNameRequest,
            Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        userService.updateName(
                userId,
                updateNameRequest.firstName(),
                updateNameRequest.lastName());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/me/email")
    public ResponseEntity<Void> updateEmail(
            @Valid @RequestBody ChangeEmailRequest changeEmailRequest,
            Authentication authentication) {
        UUID userId = UUID.fromString(authentication.getName());
        if (!userService.updateEmail(userId, changeEmailRequest.newEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/me/password")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody ChangePasswordRequest changePasswordRequest,
            Authentication authentication,
            HttpServletRequest servletRequest) {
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

    @PostMapping("/me/delete")
    public ResponseEntity<Void> deleteAccount(
            @Valid @RequestBody DeleteAccountRequest request,
            Authentication authentication,
            HttpServletRequest servletRequest) {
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
