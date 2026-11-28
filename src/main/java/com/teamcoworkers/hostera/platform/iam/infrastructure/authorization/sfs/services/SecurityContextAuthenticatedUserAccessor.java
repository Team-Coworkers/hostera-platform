package com.teamcoworkers.hostera.platform.iam.infrastructure.authorization.sfs.services;

import com.teamcoworkers.hostera.platform.iam.infrastructure.authorization.sfs.model.UserDetailsImpl;
import com.teamcoworkers.hostera.platform.iam.interfaces.acl.AuthenticatedUser;
import com.teamcoworkers.hostera.platform.iam.interfaces.acl.AuthenticatedUserAccessor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Reads the signed-in user from the Spring Security context of the current request. */
@Component
public class SecurityContextAuthenticatedUserAccessor implements AuthenticatedUserAccessor {
    @Override
    public Optional<AuthenticatedUser> authenticatedUser() {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserDetailsImpl details))
            return Optional.empty();
        return Optional.of(new AuthenticatedUser(details.getId(), details.getUsername(), details.getOrganizationId()));
    }
}
