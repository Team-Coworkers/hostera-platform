package com.teamcoworkers.hostera.platform.rooms.application.internal.queryservices;

import com.teamcoworkers.hostera.platform.rooms.application.queries.GetAllStatusPeriodsByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.rooms.application.queryservices.StatusPeriodQueryService;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.StatusPeriod;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.StatusPeriodRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StatusPeriodQueryServiceImpl implements StatusPeriodQueryService {
    private final StatusPeriodRepository statusPeriodRepository;

    public StatusPeriodQueryServiceImpl(StatusPeriodRepository statusPeriodRepository) {
        this.statusPeriodRepository = statusPeriodRepository;
    }

    @Override
    public List<StatusPeriod> handle(GetAllStatusPeriodsByPropertyIdQuery query) {
        return statusPeriodRepository.findAllByPropertyIdAndPeriod(query.propertyId(), query.from(), query.to());
    }
}
