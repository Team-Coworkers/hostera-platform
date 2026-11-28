package com.teamcoworkers.hostera.platform.iam.interfaces.rest.transform;

import com.teamcoworkers.hostera.platform.iam.domain.model.aggregates.User;
import com.teamcoworkers.hostera.platform.iam.interfaces.rest.resources.UserResource;

/** Builds the response of a user. */
public final class UserResourceFromEntityAssembler {
    private UserResourceFromEntityAssembler() {
    }

    public static UserResource toResourceFromEntity(User user) {
        return new UserResource(user.getId(), user.getUsername(), user.getOrganizationId(), user.getFullName(),
                user.getRole().value());
    }
}
