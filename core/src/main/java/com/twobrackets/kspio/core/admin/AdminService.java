package com.twobrackets.kspio.core.admin;

import com.twobrackets.kspio.core.user.Role;
import com.twobrackets.kspio.core.user.UserEntity;
import com.twobrackets.kspio.core.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.security.SecureRandom;
import java.util.*;

@Service
public class AdminService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<CreateUserResponse> createUser(CreateUserRequest request) {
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

    public List<AdminUserResponse> listUsers(Role role) {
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

    @Transactional
    public AdminUserActionResult updateUserRole(UUID userId, Role newRole){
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

    @Transactional
    public AdminUserActionResult deleteUser(UUID userId) {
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

    private AdminUserResponse toResponse(UserEntity user) {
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

    private String userSortKey(UserEntity user) {
        String firstName = user.getFirstName() == null ? "" : user.getFirstName().trim();
        String lastName = user.getLastName() == null ? "" : user.getLastName().trim();
        String fullName = (firstName + " " + lastName).trim();

        return fullName.isEmpty() ? user.getEmail() : fullName;
    }
}
