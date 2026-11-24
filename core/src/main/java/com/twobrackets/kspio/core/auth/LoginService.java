package com.twobrackets.kspio.core.auth;

import com.twobrackets.kspio.core.user.UserEntity;
import com.twobrackets.kspio.core.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class LoginService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public LoginService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<UserEntity> authenticate(String email, String password) {
        var user = userRepository.findByEmailIgnoreCase(email)
                .filter(userEntity -> checkPassword(password, userEntity.getPasswordHash()));
        user.ifPresent(userEntity -> {
            userEntity.recordSuccessfulLogin();
            userRepository.save(userEntity);
        });
        return user;
    }

    public Optional<UserEntity> findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email);
    }

    public Optional<UserEntity> findById(UUID id) {
        return userRepository.findById(id);
    }

    private boolean checkPassword(String inputPassword, String sourcePassword) {
        return passwordEncoder.matches(inputPassword, sourcePassword);
    }
}
