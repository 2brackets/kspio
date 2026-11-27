package com.twobrackets.kspio.core.auth;

import com.twobrackets.kspio.core.user.Role;
import com.twobrackets.kspio.core.user.UserEntity;
import com.twobrackets.kspio.core.user.UserRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Locale;

/**
 * Initializes an admin user on application startup if none exists.
 */
@Component
public class AdminUserInitializer implements ApplicationRunner {

    private final AuthProperties authProperties;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Constructor for AdminUserInitializer.
     *
     * @param authProperties the authentication properties
     * @param userRepository the user repository
     * @param passwordEncoder the password encoder
     */
    public AdminUserInitializer(final AuthProperties authProperties,
                                final UserRepository userRepository,
                                final PasswordEncoder passwordEncoder) {
        this.authProperties = authProperties;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Runs the admin user initialization logic on application startup.
     *
     * @param args the application arguments
     */
    @Override
    public void run(@NonNull final ApplicationArguments args) {
        if (authProperties.getMode() == AuthMode.KEYCLOAK || userRepository.count() > 0) {
            return;
        }
        String email = authProperties.getAdminEmail();
        String password = authProperties.getAdminPassword();
        if (!StringUtils.hasText(email) || !StringUtils.hasText(password)) {
            throw new IllegalStateException(
                    "Set ADMIN_USER_EMAIL and ADMIN_USER_PASSWORD to create the first admin user.");
        }
        userRepository.save(
                new UserEntity(
                        email.trim().toLowerCase(Locale.ROOT),
                        null,
                        null,
                        passwordEncoder.encode(password),
                        Role.ADMIN
                )
        );
    }
}
