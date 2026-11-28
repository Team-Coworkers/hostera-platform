package com.teamcoworkers.hostera.platform.shared.infrastructure.authorization;

/**
 * Decides whether the signed-in user may reach a property. Controllers use it for a property that
 * comes in the request body, since the path variables are already checked before the controller runs.
 */
public interface PropertyAccessPolicy {
    /** @return the organization of the signed-in user, or empty without a signed-in user */
    java.util.Optional<Long> currentOrganizationId();

    /** @return whether the property exists and belongs to the organization of the signed-in user, or true without a signed-in user */
    boolean canAccessProperty(Long propertyId);
}
