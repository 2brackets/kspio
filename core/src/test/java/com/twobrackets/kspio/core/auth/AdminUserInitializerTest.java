package com.twobrackets.kspio.core.auth;

import com.twobrackets.kspio.core.user.Role;
import com.twobrackets.kspio.core.user.UserEntity;
import com.twobrackets.kspio.core.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.ApplicationArguments;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminUserInitializerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private ApplicationArguments applicationArguments;

    private AuthProperties authProperties;
    private AdminUserInitializer initializer;

    @BeforeEach
    void setUp() {
        authProperties = new AuthProperties();
        initializer = new AdminUserInitializer(
                authProperties,
                userRepository,
                passwordEncoder);
    }

    @Test
    void createsFirstLocalAdminWithNormalizedEmailAndEncodedPassword() {
        authProperties.setMode(AuthMode.LOCAL);
        authProperties.setAdminEmail(" Admin@Example.com ");
        authProperties.setAdminPassword("secret");
        when(userRepository.count()).thenReturn(0L);
        when(passwordEncoder.encode("secret")).thenReturn("encoded-secret");

        initializer.run(applicationArguments);

        verify(userRepository).save(argThat(user ->
                user.getEmail().equals("admin@example.com")
                        && user.getPasswordHash().equals("encoded-secret")
                        && user.getRole() == Role.ADMIN
                        && !user.isMustChangePassword()));
    }

    @Test
    void doesNothingWhenUsersAlreadyExistEvenIfAdminCredentialsAreMissing() {
        authProperties.setMode(AuthMode.LOCAL);
        when(userRepository.count()).thenReturn(1L);

        initializer.run(applicationArguments);

        verify(userRepository, never()).save(any(UserEntity.class));
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void doesNothingInKeycloakMode() {
        authProperties.setMode(AuthMode.KEYCLOAK);

        initializer.run(applicationArguments);

        verify(userRepository, never()).count();
        verify(userRepository, never()).save(any(UserEntity.class));
    }

    @Test
    void failsClearlyWhenFirstLocalAdminCredentialsAreMissing() {
        authProperties.setMode(AuthMode.LOCAL);
        authProperties.setAdminEmail("admin@example.com");
        authProperties.setAdminPassword(" ");
        when(userRepository.count()).thenReturn(0L);

        assertThatThrownBy(() -> initializer.run(applicationArguments))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("ADMIN_USER_EMAIL and ADMIN_USER_PASSWORD");

        verify(userRepository, never()).save(any(UserEntity.class));
    }
}
