package com.teamcoworkers.hostera.platform.iam.interfaces.acl;

/**
 * The user who signed in to send the current request, as other bounded contexts see it.
 *
 * @param organizationId organization whose properties the user operates
 */
public record AuthenticatedUser(Long id, String username, Long organizationId) {
}
