package com.teamcoworkers.hostera.platform.shared.infrastructure.authorization;

import com.teamcoworkers.hostera.platform.shared.application.errors.ContextError;

import java.util.Optional;
import java.util.Set;

/**
 * Tells the platform which property a resource of a bounded context belongs to, so a request can
 * only reach the properties of the organization of the signed-in user. Each context resolves the
 * path variables of its own resources, such as {@code roomId} or {@code bookingId}.
 */
public interface PropertyScopeResolver {
    /** @return the path variables that this resolver understands */
    Set<String> routeKeys();

    /** @return the property of the resource identified by the path variable, or empty when it does not exist */
    Optional<Long> findPropertyId(String routeKey, Long id);

    /** @return the error that answers a missing resource, also used for a resource of another organization */
    ContextError notFoundError(String routeKey);
}
