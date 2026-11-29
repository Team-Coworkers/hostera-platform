package com.teamcoworkers.hostera.platform.accesscontrol.application.queryservices;

import com.teamcoworkers.hostera.platform.accesscontrol.application.queries.GetAccessEventByIdQuery;
import com.teamcoworkers.hostera.platform.accesscontrol.application.queries.GetAllAccessEventsByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.aggregates.AccessEvent;

import java.util.Optional;

public interface AccessEventQueryService {
    AccessEventPage handle(GetAllAccessEventsByPropertyIdQuery query);
    Optional<AccessEvent> handle(GetAccessEventByIdQuery query);
}
