package com.teamcoworkers.hostera.platform.rooms.application.internal.queryservices;

import com.teamcoworkers.hostera.platform.rooms.application.queries.GetAllRatePlansByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.rooms.application.queries.GetDailyRatesByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.rooms.application.queries.GetRatePlanByIdQuery;
import com.teamcoworkers.hostera.platform.rooms.application.queryservices.RatePlanQueryService;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.DailyRate;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.RatePlan;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.DailyRateRepository;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RatePlanRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RatePlanQueryServiceImpl implements RatePlanQueryService {
    private final RatePlanRepository ratePlanRepository;
    private final DailyRateRepository dailyRateRepository;

    public RatePlanQueryServiceImpl(RatePlanRepository ratePlanRepository, DailyRateRepository dailyRateRepository) {
        this.ratePlanRepository = ratePlanRepository;
        this.dailyRateRepository = dailyRateRepository;
    }

    @Override
    public List<RatePlan> handle(GetAllRatePlansByPropertyIdQuery query) {
        return ratePlanRepository.findAllByPropertyId(query.propertyId());
    }

    @Override
    public Optional<RatePlan> handle(GetRatePlanByIdQuery query) {
        return ratePlanRepository.findById(query.ratePlanId());
    }

    @Override
    public List<DailyRate> handle(GetDailyRatesByPropertyIdQuery query) {
        return dailyRateRepository.findAllByPropertyIdAndPeriod(query.propertyId(), query.startDate(), query.endDate());
    }
}
