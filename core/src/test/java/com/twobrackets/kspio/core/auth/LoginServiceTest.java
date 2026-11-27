package com.twobrackets.kspio.core.auth;

import com.twobrackets.kspio.core.user.Role;
import com.twobrackets.kspio.core.user.UserEntity;
import com.twobrackets.kspio.core.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private LoginService loginService;

    @BeforeEach
    void setUp() {
        loginService = new LoginService(userRepository, passwordEncoder);
    }

    @Test
    void authenticatesMatchingPasswordAndRecordsLoginTime() {
        UserEntity user = user();
        when(userRepository.findByEmailIgnoreCase("person@example.com"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret", "stored-hash")).thenReturn(true);
        when(userRepository.save(user)).thenReturn(user);

        Optional<UserEntity> result = loginService.authenticate("person@example.com", "secret");

        assertThat(result).contains(user);
        assertThat(user.getLastLoginAt()).isNotNull();
        verify(passwordEncoder).matches("secret", "stored-hash");
        verify(userRepository).save(user);
    }

    @Test
    void rejectsIncorrectPasswordWithoutSaving() {
        UserEntity user = user();
        when(userRepository.findByEmailIgnoreCase("person@example.com"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "stored-hash")).thenReturn(false);

        Optional<UserEntity> result = loginService.authenticate("person@example.com", "wrong");

        assertThat(result).isEmpty();
        assertThat(user.getLastLoginAt()).isNull();
        verify(userRepository, never()).save(user);
    }

    @Test
    void rejectsUnknownEmailWithoutCheckingPassword() {
        when(userRepository.findByEmailIgnoreCase("missing@example.com"))
                .thenReturn(Optional.empty());

        Optional<UserEntity> result =
                loginService.authenticate("missing@example.com", "secret");

        assertThat(result).isEmpty();
        verify(passwordEncoder, never()).matches("secret", "stored-hash");
        verify(userRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void findsUserById() {
        UUID userId = UUID.randomUUID();
        UserEntity user = user();
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        assertThat(loginService.findById(userId)).contains(user);
    }

    private UserEntity user() {
        return new UserEntity(
                "person@example.com",
                "First",
                "Last",
                "stored-hash",
                Role.USER);
    }
}
