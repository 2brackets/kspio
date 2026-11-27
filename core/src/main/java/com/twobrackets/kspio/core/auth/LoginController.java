package com.twobrackets.kspio.core.auth;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for user authentication operations.
 */
@RestController
@RequestMapping("/api/auth")
public class LoginController {

    private final LoginService loginService;
    private final SecurityContextRepository securityContextRepository;

    /**
     * Constructor for LoginController.
     *
     * @param loginService the login service
     * @param securityContextRepository the security context repository
     */
    public LoginController(final LoginService loginService, final SecurityContextRepository securityContextRepository) {
        this.loginService = loginService;
        this.securityContextRepository = securityContextRepository;
    }

    /**
     * Gets the current authenticated user information.
     *
     * @param authentication the authentication object
     * @return the authenticated user information
     */
    @GetMapping("/me")
    public ResponseEntity<LoginResponse> me(final Authentication authentication) {
        var userId = UUID.fromString(authentication.getName());
        var user = loginService.findById(userId);

        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        var currentUser = user.get();

        return ResponseEntity.ok(
                new LoginResponse(
                        currentUser.getId(),
                        currentUser.getEmail(),
                        currentUser.getFirstName(),
                        currentUser.getLastName(),
                        currentUser.getRole(),
                        currentUser.getCreatedAt(),
                        currentUser.isMustChangePassword()
                ));
    }

    /**
     * Authenticates a user and creates a new session.
     *
     * @param loginRequest the login credentials
     * @param servletRequest the HTTP servlet request
     * @param servletResponse the HTTP servlet response
     * @return the authenticated user information
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody final LoginRequest loginRequest,
            final HttpServletRequest servletRequest,
            final HttpServletResponse servletResponse) {
        var user = loginService.authenticate(loginRequest.email(), loginRequest.password());
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        var authenticatedUser = user.get();

        String authority = authenticatedUser.isMustChangePassword()
                ? "ROLE_PASSWORD_CHANGE_REQUIRED"
                : "ROLE_" + authenticatedUser.getRole().name();
        var authentication = UsernamePasswordAuthenticationToken.authenticated(
                authenticatedUser.getId().toString(),
                null,
                List.of(new SimpleGrantedAuthority(authority))
        );

        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        servletRequest.changeSessionId();
        securityContextRepository.saveContext(context, servletRequest, servletResponse);

        var loginResponse = new LoginResponse(
                authenticatedUser.getId(),
                authenticatedUser.getEmail(),
                authenticatedUser.getFirstName(),
                authenticatedUser.getLastName(),
                authenticatedUser.getRole(),
                authenticatedUser.getCreatedAt(),
                authenticatedUser.isMustChangePassword()
        );
        return ResponseEntity.ok(loginResponse);
    }

    /**
     * Logs out the current user and invalidates the session.
     *
     * @param servletRequest the HTTP servlet request
     * @return a ResponseEntity with no content
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(final HttpServletRequest servletRequest) {
        SecurityContextHolder.clearContext();
        var session = servletRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.noContent().build();
    }
}
