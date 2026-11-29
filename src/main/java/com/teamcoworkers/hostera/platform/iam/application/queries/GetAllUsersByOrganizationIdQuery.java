package com.teamcoworkers.hostera.platform.iam.application.queries;

/** Lists the users of an organization. */
public record GetAllUsersByOrganizationIdQuery(Long organizationId) {
}
