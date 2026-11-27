package com.twobrackets.kspio.core.auth;

import com.twobrackets.kspio.core.user.UserEntity;
import com.twobrackets.kspio.core.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

/**
 * Service for user authentication and lookup operations.
 */
@Service
public class LoginService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Constructor for LoginService.
     *
     * @param userRepository the user repository
     * @param passwordEncoder the password encoder
     */
    public LoginService(
            final UserRepository userRepository,
            final PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Authenticates a user with email and password.
     *
     * @param email the user's email address
     * @param password the user's password
     * @return an Optional containing the authenticated user, or empty if authentication fails
     */
    public Optional<UserEntity> authenticate(final String email, final String password) {
        var user = userRepository.findByEmailIgnoreCase(email)
                .filter(userEntity -> checkPassword(password, userEntity.getPasswordHash()));
        user.ifPresent(userEntity -> {
            userEntity.recordSuccessfulLogin();
            userRepository.save(userEntity);
        });
        return user;
    }

    /**
     * Finds a user by email address.
     *
     * @param email the user's email address
     * @return an Optional containing the user if found
     */
    public Optional<UserEntity> findByEmail(final String email) {
        return userRepository.findByEmailIgnoreCase(email);
    }

    /**
     * Finds a user by ID.
     *
     * @param id the user's unique identifier
     * @return an Optional containing the user if found
     */
    public Optional<UserEntity> findById(final UUID id) {
        return userRepository.findById(id);
    }

    /**
     * Checks if the input password matches the source password.
     *
     * @param inputPassword the input password to check
     * @param sourcePassword the source password to match against
     * @return true if passwords match, false otherwise
     */
    private boolean checkPassword(final String inputPassword, final String sourcePassword) {
        return passwordEncoder.matches(inputPassword, sourcePassword);
    }
}
