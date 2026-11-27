package com.twobrackets.kspio.core.auth;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration properties for authentication settings.
 */
@Setter
@Getter
@ConfigurationProperties(prefix = "app.auth")
public class AuthProperties {

    private AuthMode mode = AuthMode.LOCAL;
    private String adminEmail;
    private String adminPassword;
}
