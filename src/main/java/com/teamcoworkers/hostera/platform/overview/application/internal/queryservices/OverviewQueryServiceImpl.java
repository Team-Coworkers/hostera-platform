package com.teamcoworkers.hostera.platform.overview.application.internal.queryservices;

import com.teamcoworkers.hostera.platform.overview.application.errors.OverviewError;
import com.teamcoworkers.hostera.platform.overview.application.internal.outboundservices.acl.ExternalBookingService;
import com.teamcoworkers.hostera.platform.overview.application.internal.outboundservices.acl.ExternalPropertyService;
import com.teamcoworkers.hostera.platform.overview.application.internal.outboundservices.acl.ExternalRoomService;
import com.teamcoworkers.hostera.platform.overview.application.queries.GetPropertyOverviewQuery;
import com.teamcoworkers.hostera.platform.overview.application.queryservices.OverviewQueryService;
import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.OverviewFacts.StayFact;
import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.PropertyOverview;
import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.ReportingPeriod;
import com.teamcoworkers.hostera.platform.overview.domain.services.PropertyOverviewCalculator;
import com.teamcoworkers.hostera.platform.shared.application.internal.outboundservices.PropertyClock;
import com.teamcoworkers.hostera.platform.shared.application.result.Result;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.ArrayList;

/**
 * Builds the overview of a property. The current day and the limits of the period come from the
 * {@link PropertyClock}, so they follow the time zone of the properties and not the one of the server.
 */
@Service
public class OverviewQueryServiceImpl implements OverviewQueryService {
    private final ExternalBookingService externalBookingService;
    private final ExternalRoomService externalRoomService;
    private final ExternalPropertyService externalPropertyService;
    private final PropertyClock propertyClock;

    public OverviewQueryServiceImpl(ExternalBookingService externalBookingService, ExternalRoomService externalRoomService,
                                    ExternalPropertyService externalPropertyService, PropertyClock propertyClock) {
        this.externalBookingService = externalBookingService;
        this.externalRoomService = externalRoomService;
        this.externalPropertyService = externalPropertyService;
        this.propertyClock = propertyClock;
    }

    @Override
    public Result<PropertyOverview, OverviewError> handle(GetPropertyOverviewQuery query) {
        if (query.propertyId() == null) return Result.failure(OverviewError.INVALID_INPUT);
        var today = propertyClock.today();
        ReportingPeriod period;
        try {
            period = ReportingPeriod.of(query.from(), query.to(), today);
        } catch (IllegalArgumentException exception) {
            return Result.failure(OverviewError.INVALID_PERIOD);
        }
        var property = externalPropertyService.fetchProperty(query.propertyId());
        if (property.isEmpty()) return Result.failure(OverviewError.PROPERTY_NOT_FOUND);
        var rooms = externalRoomService.fetchRooms(query.propertyId(), today);
        var stays = new ArrayList<StayFact>(externalBookingService.fetchStays(query.propertyId(), period.from(), period.to()));
        // the arrivals of today count even when today is outside the period
        externalBookingService.fetchStays(query.propertyId(), today, today).stream()
                .filter(stay -> stays.stream().noneMatch(known -> known.bookingId().equals(stay.bookingId())))
                .forEach(stays::add);
        var payments = externalBookingService.fetchPayments(query.propertyId(),
                propertyClock.atLocalTime(period.from(), LocalTime.MIDNIGHT).toInstant(),
                propertyClock.atLocalTime(period.to().plusDays(1), LocalTime.MIDNIGHT).toInstant());
        return Result.success(PropertyOverviewCalculator.calculate(query.propertyId(), property.get().name(),
                property.get().currency(), period, today, rooms, stays, payments));
    }
}
