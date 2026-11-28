package com.teamcoworkers.hostera.platform.iam.interfaces.rest.transform;

import com.teamcoworkers.hostera.platform.iam.domain.model.aggregates.User;
import com.teamcoworkers.hostera.platform.iam.interfaces.rest.resources.AuthenticatedUserResource;

/** Builds the response of a signed-in user. */
public final class AuthenticatedUserResourceFromEntityAssembler {
    private AuthenticatedUserResourceFromEntityAssembler() {
    }

    public static AuthenticatedUserResource toResourceFromEntity(User user, String token) {
        return new AuthenticatedUserResource(user.getId(), user.getUsername(), user.getFullName(), user.getRole().value(),
                user.getOrganizationId(), token);
    }
}
