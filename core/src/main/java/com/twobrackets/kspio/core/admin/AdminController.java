package com.twobrackets.kspio.core.admin;

import com.twobrackets.kspio.core.user.Role;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * REST controller for administrative user management operations.
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    /**
     * Constructor for AdminController.
     *
     * @param adminService the admin service
     */
    public AdminController(final AdminService adminService) {
        this.adminService = adminService;
    }

    /**
     * Lists all users, optionally filtered by role.
     *
     * @param role the role to filter by (optional)
     * @return a list of user responses
     */
    @GetMapping("/users")
    public List<AdminUserResponse> listUsers(@RequestParam(required = false) final Role role) {
        return adminService.listUsers(role);
    }

    /**
     * Creates a new user with a temporary password.
     *
     * @param createUserRequest the user creation request
     * @return a ResponseEntity with the created user and temporary password
     */
    @PostMapping("/users")
    public ResponseEntity<CreateUserResponse> createUser(
            @Valid @RequestBody final CreateUserRequest createUserRequest) {
        var result = adminService.createUser(createUserRequest);
        return result.map(
                createUserResponse -> ResponseEntity
                        .status(HttpStatus.CREATED)
                        .body(createUserResponse))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.CONFLICT).build());
    }

    /**
     * Updates a user's role.
     *
     * @param userId the user's unique identifier
     * @param request the role update request
     * @return a ResponseEntity with appropriate status
     */
    @PatchMapping("/users/{userId}/role")
    public ResponseEntity<Void> updateUserRole(
            @PathVariable final UUID userId,
            @Valid @RequestBody final UpdateUserRoleRequest request) {
        return actionResponse(
                adminService.updateUserRole(userId, request.role()));
    }

    /**
     * Deletes a user.
     *
     * @param userId the user's unique identifier
     * @return a ResponseEntity with appropriate status
     */
    @DeleteMapping("/users/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable final UUID userId) {
        return actionResponse(adminService.deleteUser(userId));
    }

    /**
     * Converts an action result to an appropriate HTTP response.
     *
     * @param result the action result
     * @return a ResponseEntity with the appropriate status
     */
    private ResponseEntity<Void> actionResponse(final AdminUserActionResult result) {
        return switch (result) {
            case UPDATED, DELETED -> ResponseEntity.noContent().build();
            case NOT_FOUND -> ResponseEntity.notFound().build();
            case LAST_ADMIN -> ResponseEntity.status(HttpStatus.CONFLICT).build();
        };
    }
}
