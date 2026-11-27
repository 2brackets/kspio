package com.twobrackets.kspio.core.user;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private HttpServletRequest servletRequest;

    @Mock
    private HttpSession session;

    private UserController userController;
    private UUID userId;
    private UsernamePasswordAuthenticationToken authentication;

    @BeforeEach
    void setUp() {
        userController = new UserController(userService);
        userId = UUID.randomUUID();
        authentication = UsernamePasswordAuthenticationToken.authenticated(
                userId.toString(), null, List.of());
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void updatesOwnNameUsingSessionUuid() {
        var response = userController.updateName(
                new UpdateNameRequest("First", "Last"),
                authentication);

        assertThat(response.getStatusCode().value()).isEqualTo(204);
        verify(userService).updateName(userId, "First", "Last");
    }

    @Test
    void returnsConflictWhenEmailIsAlreadyUsed() {
        when(userService.updateEmail(userId, "taken@example.com")).thenReturn(false);

        var response = userController.updateEmail(
                new ChangeEmailRequest("taken@example.com"),
                authentication);

        assertThat(response.getStatusCode().value()).isEqualTo(409);
    }

    @Test
    void changesPasswordAndInvalidatesSessionOnSuccess() {
        when(userService.changePassword(userId, "current", "new-pass"))
                .thenReturn(true);
        when(servletRequest.getSession(false)).thenReturn(session);

        var response = userController.changePassword(
                new ChangePasswordRequest("current", "new-pass"),
                authentication,
                servletRequest);

        assertThat(response.getStatusCode().value()).isEqualTo(204);
        verify(session).invalidate();
    }

    @Test
    void keepsSessionWhenCurrentPasswordIsIncorrect() {
        when(userService.changePassword(userId, "wrong", "new-pass"))
                .thenReturn(false);

        var response = userController.changePassword(
                new ChangePasswordRequest("wrong", "new-pass"),
                authentication,
                servletRequest);

        assertThat(response.getStatusCode().value()).isEqualTo(400);
        verify(servletRequest, never()).getSession(false);
    }

    @Test
    void returnsConflictAndKeepsSessionWhenDeletingLastAdmin() {
        when(userService.deleteAccount(userId, "current"))
                .thenReturn(DeleteAccountResult.LAST_ADMIN);

        var response = userController.deleteAccount(
                new DeleteAccountRequest("current"),
                authentication,
                servletRequest);

        assertThat(response.getStatusCode().value()).isEqualTo(409);
        verify(servletRequest, never()).getSession(false);
    }

    @Test
    void invalidatesSessionAfterDeletingOwnAccount() {
        when(userService.deleteAccount(userId, "current"))
                .thenReturn(DeleteAccountResult.DELETED);
        when(servletRequest.getSession(false)).thenReturn(session);

        var response = userController.deleteAccount(
                new DeleteAccountRequest("current"),
                authentication,
                servletRequest);

        assertThat(response.getStatusCode().value()).isEqualTo(204);
        verify(session).invalidate();
    }
}
