package com.twobrackets.kspio.core.admin;

import com.twobrackets.kspio.core.user.Role;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users")
    public List<AdminUserResponse> listUsers(@RequestParam(required = false) Role role) {
        return adminService.listUsers(role);
    }

    @PostMapping("/users")
    public ResponseEntity<CreateUserResponse> createUser(
            @Valid  @RequestBody CreateUserRequest createUserRequest) {
        var result = adminService.createUser(createUserRequest);
        return result.map(
                createUserResponse -> ResponseEntity
                        .status(HttpStatus.CREATED)
                        .body(createUserResponse))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.CONFLICT).build());
    }

    @PatchMapping("/users/{userId}/role")
    public ResponseEntity<Void> updateUserRole(
            @PathVariable UUID userId,
            @Valid @RequestBody UpdateUserRoleRequest request) {
        return actionResponse(
                adminService.updateUserRole(userId, request.role()));
    }

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable UUID userId) {
        return actionResponse(adminService.deleteUser(userId));
    }

    private ResponseEntity<Void> actionResponse(AdminUserActionResult result) {
        return switch (result) {
            case UPDATED, DELETED -> ResponseEntity.noContent().build();
            case NOT_FOUND -> ResponseEntity.notFound().build();
            case LAST_ADMIN -> ResponseEntity.status(HttpStatus.CONFLICT).build();
        };
    }
}
