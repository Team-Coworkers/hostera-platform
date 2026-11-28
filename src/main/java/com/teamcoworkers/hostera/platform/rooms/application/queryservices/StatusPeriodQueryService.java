package com.teamcoworkers.hostera.platform.rooms.application.queryservices;

import com.teamcoworkers.hostera.platform.rooms.application.queries.GetAllStatusPeriodsByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.StatusPeriod;

import java.util.List;

public interface StatusPeriodQueryService {
    List<StatusPeriod> handle(GetAllStatusPeriodsByPropertyIdQuery query);
}
