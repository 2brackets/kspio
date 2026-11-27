package com.twobrackets.kspio.core.admin;

import com.twobrackets.kspio.core.user.Role;
import com.twobrackets.kspio.core.user.UserEntity;
import com.twobrackets.kspio.core.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.*;

/**
 * Service for administrative user management operations.
 */
@Service
public class AdminService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Constructor for AdminService.
     *
     * @param userRepository the user repository
     * @param passwordEncoder the password encoder
     */
    public AdminService(final UserRepository userRepository, final PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Creates a new user with a temporary password.
     *
     * @param request the user creation request
     * @return an Optional containing the created user response and temporary password,
     *         or empty if the email already exists
     */
    public Optional<CreateUserResponse> createUser(final CreateUserRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
            return Optional.empty();
        }

        byte[] randomBytes = new byte[24];
        SECURE_RANDOM.nextBytes(randomBytes);

        String temporaryPassword = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        var user = new UserEntity(
                email,
                request.firstName(),
                request.lastName(),
                passwordEncoder.encode(temporaryPassword),
                request.role()
        );
        user.requirePasswordChange();

        var savedUser = userRepository.save(user);

        return Optional.of(new CreateUserResponse(
                toResponse(savedUser),
                temporaryPassword
        ));
    }

    /**
     * Lists all users, optionally filtered by role.
     *
     * @param role the role to filter by (optional)
     * @return a list of user responses
     */
    public List<AdminUserResponse> listUsers(final Role role) {
        var users = role == null
                ? userRepository.findAll()
                : userRepository.findAllByRole(role);
        return users.stream()
                .sorted(Comparator.comparing(
                        this::userSortKey,
                        String.CASE_INSENSITIVE_ORDER))
                .map(this::toResponse)
                .toList();
    }

    /**
     * Updates a user's role.
     *
     * @param userId the user's unique identifier
     * @param newRole the new role
     * @return the action result
     */
    @Transactional
    public AdminUserActionResult updateUserRole(final UUID userId, final Role newRole) {
        var user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return AdminUserActionResult.NOT_FOUND;
        }
        if (user.getRole() == Role.ADMIN
                && newRole != Role.ADMIN
                && userRepository.countByRole(Role.ADMIN) <= 1) {
            return AdminUserActionResult.LAST_ADMIN;
        }
        user.updateRole(newRole);
        userRepository.save(user);
        return AdminUserActionResult.UPDATED;
    }

    /**
     * Deletes a user.
     *
     * @param userId the user's unique identifier
     * @return the action result
     */
    @Transactional
    public AdminUserActionResult deleteUser(final UUID userId) {
        var user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return AdminUserActionResult.NOT_FOUND;
        }
        if (user.getRole() == Role.ADMIN
                && userRepository.countByRole(Role.ADMIN) <= 1) {
            return AdminUserActionResult.LAST_ADMIN;
        }
        userRepository.delete(user);
        return AdminUserActionResult.DELETED;
    }

    /**
     * Converts a UserEntity to an AdminUserResponse.
     *
     * @param user the user entity
     * @return the user response
     */
    private AdminUserResponse toResponse(final UserEntity user) {
        return new AdminUserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole(),
                user.getCreatedAt(),
                user.getLastLoginAt()
        );
    }

    /**
     * Generates a sort key for a user based on their name or email.
     *
     * @param user the user entity
     * @return the sort key
     */
    private String userSortKey(final UserEntity user) {
        String firstName = user.getFirstName() == null ? "" : user.getFirstName().trim();
        String lastName = user.getLastName() == null ? "" : user.getLastName().trim();
        String fullName = (firstName + " " + lastName).trim();

        return fullName.isEmpty() ? user.getEmail() : fullName;
    }
}
