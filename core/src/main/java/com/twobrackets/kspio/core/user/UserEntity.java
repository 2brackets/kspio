package com.twobrackets.kspio.core.user;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "email", nullable = false, unique = true, length = 320)
    private String email;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "must_change_password", nullable = false)
    private boolean mustChangePassword;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 50)
    private Role role;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "last_login_at")
    private Instant lastLoginAt;

    /**
     * Constructor for creating a new UserEntity.
     *
     * @param email the user's email address
     * @param firstName the user's first name
     * @param lastName the user's last name
     * @param passwordHash the hashed password
     * @param role the user's role
     */
    public UserEntity(
        final String email,
        final String firstName,
        final String lastName,
        final String passwordHash,
        final Role role) {
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    /**
     * Records the current time as the user's last login.
     */
    public void recordSuccessfulLogin() {
        this.lastLoginAt = Instant.now();
    }

    /**
     * Updates the user's email address.
     *
     * @param email the new email address
     */
    public void updateEmail(final String email) {
        this.email = email;
    }

    /**
     * Updates the user's name.
     *
     * @param firstName the new first name
     * @param lastName the new last name
     */
    public void updateName(final String firstName, final String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
    }

    /**
     * Updates the user's password hash.
     *
     * @param passwordHash the new password hash
     */
    public void updatePasswordHash(final String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /**
     * Updates the user's role.
     *
     * @param role the new role
     */
    public void updateRole(final Role role) {
        this.role = role;
    }

    /**
     * Marks the user to require a password change on next login.
     */
    public void requirePasswordChange() {
        this.mustChangePassword = true;
    }

    /**
     * Marks the user password change as completed.
     */
    public void completePasswordChange() {
        this.mustChangePassword = false;
    }
}
