package com.teamcoworkers.hostera.platform.rooms.application.queryservices;

import com.teamcoworkers.hostera.platform.rooms.application.queries.GetAllRatePlansByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.rooms.application.queries.GetDailyRatesByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.rooms.application.queries.GetRatePlanByIdQuery;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.DailyRate;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.RatePlan;

import java.util.List;
import java.util.Optional;

public interface RatePlanQueryService {
    List<RatePlan> handle(GetAllRatePlansByPropertyIdQuery query);
    Optional<RatePlan> handle(GetRatePlanByIdQuery query);
    List<DailyRate> handle(GetDailyRatesByPropertyIdQuery query);
}
