package com.teamcoworkers.hostera.platform.accesscontrol.application.internal.queryservices;

import com.teamcoworkers.hostera.platform.accesscontrol.application.queries.GetAccessEventByIdQuery;
import com.teamcoworkers.hostera.platform.accesscontrol.application.queries.GetAllAccessEventsByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.accesscontrol.application.queryservices.AccessEventPage;
import com.teamcoworkers.hostera.platform.accesscontrol.application.queryservices.AccessEventQueryService;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.aggregates.AccessEvent;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.repositories.AccessEventRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AccessEventQueryServiceImpl implements AccessEventQueryService {
    private final AccessEventRepository accessEventRepository;

    public AccessEventQueryServiceImpl(AccessEventRepository accessEventRepository) {
        this.accessEventRepository = accessEventRepository;
    }

    @Override
    public AccessEventPage handle(GetAllAccessEventsByPropertyIdQuery query) {
        return new AccessEventPage(accessEventRepository.findAllMatching(query.criteria(), query.page(), query.pageSize()),
                accessEventRepository.countMatching(query.criteria()));
    }

    @Override
    public Optional<AccessEvent> handle(GetAccessEventByIdQuery query) {
        return accessEventRepository.findById(query.accessEventId());
    }
}
