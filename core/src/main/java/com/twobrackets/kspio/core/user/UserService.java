package com.twobrackets.kspio.core.user;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void updateName(UUID userId, String firstName, String lastName) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));
        user.updateName(firstName, lastName);
        userRepository.save(user);
    }

    public boolean updateEmail(UUID userId, String newEmail) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));
        String normalizedEmail = newEmail.trim().toLowerCase(Locale.ROOT);
        if (emailExistsForAnotherUser(normalizedEmail, userId)) {
            return false;
        }
        user.updateEmail(normalizedEmail);
        userRepository.save(user);
        return true;
    }

    public boolean emailExistsForAnotherUser(String email, UUID userId) {
        return userRepository.existsByEmailIgnoreCaseAndIdNot(
                email.trim(),
                userId);
    }

    public boolean changePassword(UUID userId, String currentPassword, String newPassword) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            return false;
        }
        user.updatePasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        return true;
    }

    @Transactional
    public DeleteAccountResult deleteAccount(UUID userId, String currentPassword) {
        var user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"));
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            return DeleteAccountResult.INVALID_PASSWORD;
        }
        if (user.getRole() == Role.ADMIN
                && userRepository.countByRole(Role.ADMIN) <= 1) {
            return DeleteAccountResult.LAST_ADMIN;
        }
        userRepository.delete(user);
        return DeleteAccountResult.DELETED;
    }
}
