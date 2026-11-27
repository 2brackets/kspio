package com.twobrackets.kspio.core.auth;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;

/**
 * REST controller for authentication configuration endpoints.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthConfigController {

    private final AuthProperties authProperties;

    /**
     * Constructor for AuthConfigController.
     *
     * @param authProperties the authentication configuration properties
     */
    public AuthConfigController(final AuthProperties authProperties) {
        this.authProperties = authProperties;
    }

    /**
     * Gets the current authentication configuration.
     *
     * @return the authentication config response
     */
    @GetMapping("/config")
    public AuthConfigResponse getAuthConfig() {
        return new AuthConfigResponse(
                authProperties
                        .getMode()
                        .name()
                        .toLowerCase(Locale.ROOT));
    }

    /**
     * Gets the CSRF token.
     *
     * @param csrfToken the CSRF token from the security context
     * @return the CSRF token
     */
    @GetMapping("/csrf")
    public CsrfToken csrf(final CsrfToken csrfToken) {
        return csrfToken;
    }
}
