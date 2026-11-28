package com.teamcoworkers.hostera.platform.iam.interfaces.acl;

import java.util.Optional;

/** Gives other bounded contexts the user who signed in to send the current request. */
public interface AuthenticatedUserAccessor {
    /**
     * @return the signed-in user, or empty when the request has no valid bearer token, such as a
     * sign-in request, or when the security of the platform is turned off for development
     */
    Optional<AuthenticatedUser> authenticatedUser();
}
