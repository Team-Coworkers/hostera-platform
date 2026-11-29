package com.teamcoworkers.hostera.platform.iam.application.commands;

import com.teamcoworkers.hostera.platform.iam.domain.model.valueobjects.UserRole;

/** Changes the full name and role of a user. */
public record UpdateUserProfileCommand(Long userId, String fullName, UserRole role) {
}
