package com.teamcoworkers.hostera.platform.iam.domain.model.aggregates;

import com.teamcoworkers.hostera.platform.iam.domain.model.entities.Role;
import com.teamcoworkers.hostera.platform.iam.domain.model.valueobjects.UserRole;
import com.teamcoworkers.hostera.platform.shared.domain.model.aggregates.AbstractDomainAggregateRoot;
import lombok.Getter;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * User aggregate root: a person who signs in to Hostera on behalf of an organization.
 * <p>
 * Invariants: the username is not blank and has at most {@value #USERNAME_MAX_LENGTH} characters;
 * the password is stored hashed; the full name has from {@value #FULL_NAME_MIN_LENGTH} to
 * {@value #FULL_NAME_MAX_LENGTH} characters; the user belongs to one organization, and only reaches
 * the properties of that organization; and the user has a role that describes what it does there.
 * </p>
 */
@Getter
public class User extends AbstractDomainAggregateRoot<User> {
    public static final int USERNAME_MAX_LENGTH = 50;
    public static final int FULL_NAME_MIN_LENGTH = 2;
    public static final int FULL_NAME_MAX_LENGTH = 100;

    private Long id;
    private String username;
    private String password;
    private String fullName;
    private UserRole role;
    private Long organizationId;
    private Set<Role> roles;

    public User(String username, String password, String fullName, UserRole role, Long organizationId, List<Role> roles) {
        this.username = normalizeUsername(username);
        if (password == null || password.isBlank()) throw new IllegalArgumentException("Encoded password must not be blank");
        if (organizationId == null || organizationId <= 0)
            throw new IllegalArgumentException("Organization id must be a positive number");
        this.password = password;
        this.fullName = normalizeFullName(fullName);
        this.role = Objects.requireNonNull(role, "Role must not be null");
        this.organizationId = organizationId;
        this.roles = new HashSet<>();
        if (roles != null && !roles.isEmpty()) addRoles(roles);
    }

    public static User reconstitute(Long id, String username, String password, String fullName, UserRole role,
                                    Long organizationId, Set<Role> roles) {
        var user = new User(username, password, fullName == null || fullName.isBlank() ? username : fullName,
                role == null ? UserRole.OPERATIONS_MANAGER : role,
                organizationId == null || organizationId <= 0 ? 1L : organizationId, List.of());
        user.id = id;
        user.roles = roles != null ? new HashSet<>(roles) : new HashSet<>();
        return user;
    }

    /** Changes the full name and the role of the user. */
    public User updateProfile(String fullName, UserRole role) {
        this.fullName = normalizeFullName(fullName);
        this.role = Objects.requireNonNull(role, "Role must not be null");
        return this;
    }

    public User addRole(Role role) {
        this.roles.add(Objects.requireNonNull(role, "Role must not be null"));
        return this;
    }

    public User addRoles(List<Role> roles) {
        Role.validateRoleSet(roles).forEach(this::addRole);
        return this;
    }

    private static String normalizeUsername(String username) {
        if (username == null || username.isBlank()) throw new IllegalArgumentException("Username must not be blank");
        var normalized = username.trim();
        if (normalized.length() > USERNAME_MAX_LENGTH)
            throw new IllegalArgumentException("The username cannot be longer than %d characters".formatted(USERNAME_MAX_LENGTH));
        return normalized;
    }

    private static String normalizeFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) throw new IllegalArgumentException("Full name must not be blank");
        var normalized = fullName.trim();
        if (normalized.length() < FULL_NAME_MIN_LENGTH || normalized.length() > FULL_NAME_MAX_LENGTH)
            throw new IllegalArgumentException("The full name must have between %d and %d characters"
                    .formatted(FULL_NAME_MIN_LENGTH, FULL_NAME_MAX_LENGTH));
        return normalized;
    }
}
