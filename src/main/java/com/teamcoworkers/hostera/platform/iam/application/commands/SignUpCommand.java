package com.teamcoworkers.hostera.platform.iam.application.commands;

import com.teamcoworkers.hostera.platform.iam.domain.model.valueobjects.UserRole;

/**
 * Registers a user. Without an organization, the user starts a new organization and manages its
 * operations; with one, the user joins it with the given role.
 *
 * @param organizationId organization the user joins, or {@code null} to start a new one
 * @param role           role of the user in an existing organization; ignored for a new organization
 */
public record SignUpCommand(String username, String password, String fullName, Long organizationId, UserRole role) {
    public static final int PASSWORD_MIN_LENGTH = 8;
    public static final int PASSWORD_MAX_LENGTH = 64;

    /** Registers a user that starts a new organization. */
    public SignUpCommand(String username, String password, String fullName) {
        this(username, password, fullName, null, UserRole.OPERATIONS_MANAGER);
    }
}
