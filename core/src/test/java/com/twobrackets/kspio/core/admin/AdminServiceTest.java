package com.twobrackets.kspio.core.admin;

import com.twobrackets.kspio.core.user.Role;
import com.twobrackets.kspio.core.user.UserEntity;
import com.twobrackets.kspio.core.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private AdminService adminService;

    @BeforeEach
    void setUp() {
        adminService = new AdminService(userRepository, passwordEncoder);
    }

    @Test
    void createsUserWithNormalizedEmailHashedTemporaryPasswordAndChangeRequired() {
        CreateUserRequest request = new CreateUserRequest(
                "New.User@Example.com",
                "New",
                "User",
                Role.USER);
        when(userRepository.findByEmailIgnoreCase("new.user@example.com"))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("encoded-temporary-password");
        when(userRepository.save(any(UserEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Optional<CreateUserResponse> result = adminService.createUser(request);

        assertThat(result).isPresent();
        CreateUserResponse response = result.orElseThrow();
        assertThat(response.user().email()).isEqualTo("new.user@example.com");
        assertThat(response.temporaryPassword()).matches("[A-Za-z0-9_-]{32}");
        verify(passwordEncoder).encode(response.temporaryPassword());
        verify(userRepository).save(org.mockito.ArgumentMatchers.argThat(user ->
                user.getEmail().equals("new.user@example.com")
                        && user.getPasswordHash().equals("encoded-temporary-password")
                        && user.getRole() == Role.USER
                        && user.isMustChangePassword()));
    }

    @Test
    void doesNotCreateUserWhenEmailAlreadyExists() {
        CreateUserRequest request = new CreateUserRequest(
                "person@example.com",
                null,
                null,
                Role.USER);
        when(userRepository.findByEmailIgnoreCase("person@example.com"))
                .thenReturn(Optional.of(user(Role.USER)));

        assertThat(adminService.createUser(request)).isEmpty();

        verify(userRepository, never()).save(any(UserEntity.class));
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void listsUsersAlphabeticallyByNameWithEmailFallback() {
        UserEntity zoe = new UserEntity(
                "zoe@example.com", "Zoe", "Able", "hash", Role.USER);
        UserEntity alice = new UserEntity(
                "alice@example.com", "Alice", "Able", "hash", Role.ADMIN);
        UserEntity unnamed = new UserEntity(
                "blank@example.com", null, null, "hash", Role.USER);
        when(userRepository.findAll()).thenReturn(List.of(zoe, unnamed, alice));

        List<AdminUserResponse> users = adminService.listUsers(null);

        assertThat(users)
                .extracting(AdminUserResponse::email)
                .containsExactly("alice@example.com", "blank@example.com", "zoe@example.com");
    }

    @Test
    void filtersUsersByRole() {
        UserEntity admin = user(Role.ADMIN);
        when(userRepository.findAllByRole(Role.ADMIN)).thenReturn(List.of(admin));

        List<AdminUserResponse> users = adminService.listUsers(Role.ADMIN);

        assertThat(users).hasSize(1);
        assertThat(users.getFirst().role()).isEqualTo(Role.ADMIN);
        verify(userRepository, never()).findAll();
    }

    @Test
    void doesNotDemoteTheLastAdmin() {
        UUID userId = UUID.randomUUID();
        UserEntity admin = user(Role.ADMIN);
        when(userRepository.findById(userId)).thenReturn(Optional.of(admin));
        when(userRepository.countByRole(Role.ADMIN)).thenReturn(1L);

        AdminUserActionResult result = adminService.updateUserRole(userId, Role.USER);

        assertThat(result).isEqualTo(AdminUserActionResult.LAST_ADMIN);
        assertThat(admin.getRole()).isEqualTo(Role.ADMIN);
        verify(userRepository, never()).save(admin);
    }

    @Test
    void demotesAdminWhenAnotherAdminExists() {
        UUID userId = UUID.randomUUID();
        UserEntity admin = user(Role.ADMIN);
        when(userRepository.findById(userId)).thenReturn(Optional.of(admin));
        when(userRepository.countByRole(Role.ADMIN)).thenReturn(2L);
        when(userRepository.save(admin)).thenReturn(admin);

        AdminUserActionResult result = adminService.updateUserRole(userId, Role.USER);

        assertThat(result).isEqualTo(AdminUserActionResult.UPDATED);
        assertThat(admin.getRole()).isEqualTo(Role.USER);
        verify(userRepository).save(admin);
    }

    @Test
    void doesNotDeleteTheLastAdmin() {
        UUID userId = UUID.randomUUID();
        UserEntity admin = user(Role.ADMIN);
        when(userRepository.findById(userId)).thenReturn(Optional.of(admin));
        when(userRepository.countByRole(Role.ADMIN)).thenReturn(1L);

        AdminUserActionResult result = adminService.deleteUser(userId);

        assertThat(result).isEqualTo(AdminUserActionResult.LAST_ADMIN);
        verify(userRepository, never()).delete(admin);
    }

    @Test
    void deletesNonAdminUser() {
        UUID userId = UUID.randomUUID();
        UserEntity user = user(Role.USER);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        AdminUserActionResult result = adminService.deleteUser(userId);

        assertThat(result).isEqualTo(AdminUserActionResult.DELETED);
        verify(userRepository).delete(user);
    }

    @Test
    void returnsNotFoundWhenUpdatingMissingUser() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        AdminUserActionResult result = adminService.updateUserRole(userId, Role.USER);

        assertThat(result).isEqualTo(AdminUserActionResult.NOT_FOUND);
        verify(userRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void returnsNotFoundWhenDeletingMissingUser() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        AdminUserActionResult result = adminService.deleteUser(userId);

        assertThat(result).isEqualTo(AdminUserActionResult.NOT_FOUND);
        verify(userRepository, never()).delete(org.mockito.ArgumentMatchers.any());
    }

    private UserEntity user(Role role) {
        return new UserEntity(
                "person@example.com",
                "First",
                "Last",
                "encoded-password",
                role);
    }
}
