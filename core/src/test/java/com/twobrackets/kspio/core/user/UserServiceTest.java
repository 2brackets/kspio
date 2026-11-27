package com.twobrackets.kspio.core.user;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, passwordEncoder);
    }

    @Test
    void updatesNameAndSavesUser() {
        UUID userId = UUID.randomUUID();
        UserEntity user = user(Role.USER, "old-hash");
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        userService.updateName(userId, "New", "Name");

        assertThat(user.getFirstName()).isEqualTo("New");
        assertThat(user.getLastName()).isEqualTo("Name");
        verify(userRepository).save(user);
    }

    @Test
    void normalizesEmailBeforeCheckingAndUpdating() {
        UUID userId = UUID.randomUUID();
        UserEntity user = user(Role.USER, "old-hash");
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmailIgnoreCaseAndIdNot("new@example.com", userId))
                .thenReturn(false);
        when(userRepository.save(user)).thenReturn(user);

        boolean updated = userService.updateEmail(userId, " New@Example.com ");

        assertThat(updated).isTrue();
        assertThat(user.getEmail()).isEqualTo("new@example.com");
        verify(userRepository).save(user);
    }

    @Test
    void doesNotUpdateEmailAlreadyUsedByAnotherUser() {
        UUID userId = UUID.randomUUID();
        UserEntity user = user(Role.USER, "old-hash");
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmailIgnoreCaseAndIdNot("taken@example.com", userId))
                .thenReturn(true);

        boolean updated = userService.updateEmail(userId, "taken@example.com");

        assertThat(updated).isFalse();
        assertThat(user.getEmail()).isEqualTo("person@example.com");
        verify(userRepository, never()).save(user);
    }

    @Test
    void changesPasswordOnlyWhenCurrentPasswordMatches() {
        UUID userId = UUID.randomUUID();
        UserEntity user = user(Role.USER, "old-hash");
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("current", "old-hash")).thenReturn(true);
        when(passwordEncoder.encode("new-password")).thenReturn("new-hash");
        when(userRepository.save(user)).thenReturn(user);

        boolean changed = userService.changePassword(userId, "current", "new-password");

        assertThat(changed).isTrue();
        assertThat(user.getPasswordHash()).isEqualTo("new-hash");
        assertThat(user.isMustChangePassword()).isFalse();
        verify(userRepository).save(user);
    }

    @Test
    void leavesPasswordUnchangedWhenCurrentPasswordIsWrong() {
        UUID userId = UUID.randomUUID();
        UserEntity user = user(Role.USER, "old-hash");
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "old-hash")).thenReturn(false);

        boolean changed = userService.changePassword(userId, "wrong", "new-password");

        assertThat(changed).isFalse();
        assertThat(user.getPasswordHash()).isEqualTo("old-hash");
        verify(passwordEncoder, never()).encode("new-password");
        verify(userRepository, never()).save(user);
    }

    @Test
    void rejectsDeletionWhenPasswordIsWrong() {
        UUID userId = UUID.randomUUID();
        UserEntity user = user(Role.USER, "old-hash");
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "old-hash")).thenReturn(false);

        DeleteAccountResult result = userService.deleteAccount(userId, "wrong");

        assertThat(result).isEqualTo(DeleteAccountResult.INVALID_PASSWORD);
        verify(userRepository, never()).delete(user);
    }

    @Test
    void preventsDeletionOfLastAdmin() {
        UUID userId = UUID.randomUUID();
        UserEntity admin = user(Role.ADMIN, "old-hash");
        when(userRepository.findById(userId)).thenReturn(Optional.of(admin));
        when(passwordEncoder.matches("current", "old-hash")).thenReturn(true);
        when(userRepository.countByRole(Role.ADMIN)).thenReturn(1L);

        DeleteAccountResult result = userService.deleteAccount(userId, "current");

        assertThat(result).isEqualTo(DeleteAccountResult.LAST_ADMIN);
        verify(userRepository, never()).delete(admin);
    }

    @Test
    void deletesUserWhenPasswordMatchesAndNotLastAdmin() {
        UUID userId = UUID.randomUUID();
        UserEntity user = user(Role.USER, "old-hash");
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("current", "old-hash")).thenReturn(true);

        DeleteAccountResult result = userService.deleteAccount(userId, "current");

        assertThat(result).isEqualTo(DeleteAccountResult.DELETED);
        verify(userRepository).delete(user);
    }

    @Test
    void throwsWhenAuthenticatedUserDoesNotExist() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateName(userId, "First", "Last"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Authenticated user not found");
    }

    private UserEntity user(Role role, String passwordHash) {
        return new UserEntity(
                "person@example.com",
                "First",
                "Last",
                passwordHash,
                role);
    }
}
