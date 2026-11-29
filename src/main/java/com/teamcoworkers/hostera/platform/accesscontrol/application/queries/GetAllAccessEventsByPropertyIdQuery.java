package com.teamcoworkers.hostera.platform.accesscontrol.application.queries;

import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.queries.AccessEventCriteria;

/** One page of the access events of a property that match the criteria; pages start at 1. */
public record GetAllAccessEventsByPropertyIdQuery(AccessEventCriteria criteria, int page, int pageSize) {
}
