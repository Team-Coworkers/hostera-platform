package com.teamcoworkers.hostera.platform.accesscontrol.application.queryservices;

import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.aggregates.AccessEvent;

import java.util.List;

/** One page of access events and the number of events that match the criteria. */
public record AccessEventPage(List<AccessEvent> accessEvents, long totalCount) {
}
