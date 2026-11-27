package com.twobrackets.kspio.core.admin;

import com.twobrackets.kspio.core.security.SecurityConfig;
import com.twobrackets.kspio.core.user.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminController.class)
@Import(SecurityConfig.class)
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminService adminService;

    @Test
    void deniesUserRoleAccessToAdminEndpoint() throws Exception {
        mockMvc.perform(get("/api/admin/users")
                        .with(user("user").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    void permitsAdminAccessToUserList() throws Exception {
        when(adminService.listUsers(Role.ADMIN)).thenReturn(java.util.List.of());

        mockMvc.perform(get("/api/admin/users")
                        .param("role", "ADMIN")
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void returnsConflictWhenRoleChangeWouldRemoveLastAdmin() throws Exception {
        UUID userId = UUID.randomUUID();
        when(adminService.updateUserRole(userId, Role.USER))
                .thenReturn(AdminUserActionResult.LAST_ADMIN);

        mockMvc.perform(patch("/api/admin/users/{userId}/role", userId)
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"USER\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void returnsBadRequestForInvalidRole() throws Exception {
        UUID userId = UUID.randomUUID();

        mockMvc.perform(patch("/api/admin/users/{userId}/role", userId)
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":null}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createsUserAndReturnsCreatedStatus() throws Exception {
        var userResponse = new AdminUserResponse(
                UUID.randomUUID(),
                "person@example.com",
                "First",
                "Last",
                Role.USER,
                Instant.now(),
                null);
        when(adminService.createUser(org.mockito.ArgumentMatchers.any(CreateUserRequest.class)))
                .thenReturn(Optional.of(new CreateUserResponse(userResponse, "temporary-password")));

        mockMvc.perform(post("/api/admin/users")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "person@example.com",
                                  "firstName": "First",
                                  "lastName": "Last",
                                  "role": "USER"
                                }
                                """))
                .andExpect(status().isCreated());
    }

    @Test
    void returnsConflictWhenCreatingDuplicateEmail() throws Exception {
        when(adminService.createUser(org.mockito.ArgumentMatchers.any(CreateUserRequest.class)))
                .thenReturn(Optional.empty());

        mockMvc.perform(post("/api/admin/users")
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "person@example.com",
                                  "role": "USER"
                                }
                                """))
                .andExpect(status().isConflict());
    }

    @Test
    void returnsNotFoundWhenDeletingUnknownUser() throws Exception {
        UUID userId = UUID.randomUUID();
        when(adminService.deleteUser(userId)).thenReturn(AdminUserActionResult.NOT_FOUND);

        mockMvc.perform(delete("/api/admin/users/{userId}", userId)
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf()))
                .andExpect(status().isNotFound());
    }

    @Test
    void returnsNoContentWhenRoleChangeSucceeds() throws Exception {
        UUID userId = UUID.randomUUID();
        when(adminService.updateUserRole(userId, Role.USER))
                .thenReturn(AdminUserActionResult.UPDATED);

        mockMvc.perform(patch("/api/admin/users/{userId}/role", userId)
                        .with(user("admin").roles("ADMIN"))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"USER\"}"))
                .andExpect(status().isNoContent());
    }
}
