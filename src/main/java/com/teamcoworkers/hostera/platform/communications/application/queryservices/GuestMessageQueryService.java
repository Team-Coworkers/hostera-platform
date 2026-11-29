package com.teamcoworkers.hostera.platform.communications.application.queryservices;

import com.teamcoworkers.hostera.platform.communications.application.queries.GetAllGuestMessagesByBookingIdQuery;
import com.teamcoworkers.hostera.platform.communications.domain.model.aggregates.GuestMessage;

import java.util.List;

public interface GuestMessageQueryService {
    List<GuestMessage> handle(GetAllGuestMessagesByBookingIdQuery query);
}
