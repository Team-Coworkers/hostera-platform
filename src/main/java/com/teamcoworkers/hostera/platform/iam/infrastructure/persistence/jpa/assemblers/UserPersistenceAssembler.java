package com.teamcoworkers.hostera.platform.iam.infrastructure.persistence.jpa.assemblers;

import com.teamcoworkers.hostera.platform.iam.domain.model.aggregates.User;
import com.teamcoworkers.hostera.platform.iam.domain.model.entities.Role;
import com.teamcoworkers.hostera.platform.iam.domain.model.valueobjects.UserRole;
import com.teamcoworkers.hostera.platform.iam.infrastructure.persistence.jpa.entities.UserPersistenceEntity;

import java.util.HashSet;
import java.util.stream.Collectors;

/** Maps users between the IAM domain and its JPA persistence model. */
public final class UserPersistenceAssembler {
    private UserPersistenceAssembler() {
    }

    public static User toDomainFromPersistence(UserPersistenceEntity entity) {
        if (entity == null) return null;
        var roles = entity.getRoles() == null
                ? new HashSet<Role>()
                : entity.getRoles().stream().map(RolePersistenceAssembler::toDomainFromPersistence).collect(Collectors.toSet());
        var role = entity.getProfileRole() == null || entity.getProfileRole().isBlank()
                ? UserRole.OPERATIONS_MANAGER : UserRole.fromValue(entity.getProfileRole());
        return User.reconstitute(entity.getId(), entity.getUsername(), entity.getPassword(), entity.getFullName(), role,
                entity.getOrganizationId(), roles);
    }

    public static UserPersistenceEntity toPersistenceFromDomain(User user) {
        if (user == null) return null;
        var entity = new UserPersistenceEntity();
        if (user.getId() != null) entity.setId(user.getId());
        entity.setUsername(user.getUsername());
        entity.setPassword(user.getPassword());
        entity.setFullName(user.getFullName());
        entity.setProfileRole(user.getRole().value());
        entity.setOrganizationId(user.getOrganizationId());
        entity.setRoles(user.getRoles() == null
                ? new HashSet<>()
                : user.getRoles().stream().map(RolePersistenceAssembler::toPersistenceFromDomain).collect(Collectors.toSet()));
        return entity;
    }
}
