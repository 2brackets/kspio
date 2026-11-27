package com.twobrackets.kspio.core.auth;

import com.twobrackets.kspio.core.user.Role;
import com.twobrackets.kspio.core.user.UserEntity;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginControllerTest {

    @Mock
    private LoginService loginService;

    @Mock
    private SecurityContextRepository securityContextRepository;

    @Mock
    private HttpServletRequest servletRequest;

    @Mock
    private HttpServletResponse servletResponse;

    @Mock
    private HttpSession session;

    private LoginController loginController;

    @BeforeEach
    void setUp() {
        loginController = new LoginController(loginService, securityContextRepository);
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void successfulLoginSavesAuthenticatedContextInSessionRepository() {
        UserEntity user = user(Role.ADMIN, false);
        when(loginService.authenticate("person@example.com", "secret"))
                .thenReturn(Optional.of(user));

        var response = loginController.login(
                new LoginRequest("person@example.com", "secret"),
                servletRequest,
                servletResponse);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().mustChangePassword()).isFalse();
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertThat(authentication.getName()).isEqualTo(user.getId().toString());
        assertThat(authentication.getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_ADMIN");
        verify(servletRequest).changeSessionId();
        verify(securityContextRepository).saveContext(
                SecurityContextHolder.getContext(),
                servletRequest,
                servletResponse);
    }

    @Test
    void temporaryPasswordLoginGetsRestrictedAuthority() {
        UserEntity user = user(Role.USER, true);
        when(loginService.authenticate("person@example.com", "temporary"))
                .thenReturn(Optional.of(user));

        loginController.login(
                new LoginRequest("person@example.com", "temporary"),
                servletRequest,
                servletResponse);

        assertThat(SecurityContextHolder.getContext().getAuthentication().getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_PASSWORD_CHANGE_REQUIRED");
    }

    @Test
    void invalidCredentialsDoNotCreateAuthenticatedSession() {
        when(loginService.authenticate("person@example.com", "wrong"))
                .thenReturn(Optional.empty());

        var response = loginController.login(
                new LoginRequest("person@example.com", "wrong"),
                servletRequest,
                servletResponse);

        assertThat(response.getStatusCode().value()).isEqualTo(401);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(securityContextRepository, never())
                .saveContext(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any(),
                        org.mockito.ArgumentMatchers.any());
    }

    @Test
    void meReturnsUserFromUuidPrincipal() {
        UUID userId = UUID.randomUUID();
        UserEntity user = user(Role.USER, false);
        var authentication = org.springframework.security.authentication.UsernamePasswordAuthenticationToken
                .authenticated(userId.toString(), null, java.util.List.of());
        when(loginService.findById(userId)).thenReturn(Optional.of(user));

        var response = loginController.me(authentication);

        assertThat(response.getStatusCode().value()).isEqualTo(200);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().email()).isEqualTo("person@example.com");
    }

    @Test
    void meReturnsUnauthorizedWhenPrincipalUserNoLongerExists() {
        UUID userId = UUID.randomUUID();
        var authentication = org.springframework.security.authentication.UsernamePasswordAuthenticationToken
                .authenticated(userId.toString(), null, java.util.List.of());
        when(loginService.findById(userId)).thenReturn(Optional.empty());

        var response = loginController.me(authentication);

        assertThat(response.getStatusCode().value()).isEqualTo(401);
    }

    @Test
    void logoutInvalidatesExistingSession() {
        when(servletRequest.getSession(false)).thenReturn(session);

        var response = loginController.logout(servletRequest);

        assertThat(response.getStatusCode().value()).isEqualTo(204);
        verify(session).invalidate();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    private UserEntity user(Role role, boolean mustChangePassword) {
        UserEntity user = new UserEntity(
                "person@example.com",
                "First",
                "Last",
                "encoded-password",
                role);
        ReflectionTestUtils.setField(user, "id", UUID.randomUUID());
        if (mustChangePassword) {
            user.requirePasswordChange();
        }
        return user;
    }
}
