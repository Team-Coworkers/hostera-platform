package com.teamcoworkers.hostera.platform.communications.application.internal.queryservices;

import com.teamcoworkers.hostera.platform.communications.application.queries.GetAllGuestMessagesByBookingIdQuery;
import com.teamcoworkers.hostera.platform.communications.application.queryservices.GuestMessageQueryService;
import com.teamcoworkers.hostera.platform.communications.domain.model.aggregates.GuestMessage;
import com.teamcoworkers.hostera.platform.communications.domain.repositories.GuestMessageRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GuestMessageQueryServiceImpl implements GuestMessageQueryService {
    private final GuestMessageRepository guestMessageRepository;

    public GuestMessageQueryServiceImpl(GuestMessageRepository guestMessageRepository) {
        this.guestMessageRepository = guestMessageRepository;
    }

    @Override
    public List<GuestMessage> handle(GetAllGuestMessagesByBookingIdQuery query) {
        return guestMessageRepository.findAllByBookingId(query.bookingId());
    }
}
