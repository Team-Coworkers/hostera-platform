package com.teamcoworkers.hostera.platform.overview.interfaces.rest.transform;

import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.PropertyOverview;
import com.teamcoworkers.hostera.platform.overview.interfaces.rest.resources.PropertyOverviewResource;
import com.teamcoworkers.hostera.platform.overview.interfaces.rest.resources.PropertyOverviewResource.ArrivalResource;
import com.teamcoworkers.hostera.platform.overview.interfaces.rest.resources.PropertyOverviewResource.DailyOccupancyResource;
import com.teamcoworkers.hostera.platform.overview.interfaces.rest.resources.PropertyOverviewResource.OccupancyResource;
import com.teamcoworkers.hostera.platform.overview.interfaces.rest.resources.PropertyOverviewResource.RevenueResource;
import com.teamcoworkers.hostera.platform.overview.interfaces.rest.resources.PropertyOverviewResource.RoomRevenueResource;
import com.teamcoworkers.hostera.platform.overview.interfaces.rest.resources.PropertyOverviewResource.RoomStatusResource;

public final class PropertyOverviewResourceAssembler {
    private PropertyOverviewResourceAssembler() {
    }

    public static PropertyOverviewResource toResource(PropertyOverview overview) {
        var occupancy = overview.occupancy();
        return new PropertyOverviewResource(overview.propertyId(), overview.propertyName(), overview.currency(),
                overview.period().from(), overview.period().to(), overview.today(),
                new RevenueResource(overview.totalRevenue(), overview.revenueByRoom().stream()
                        .map(room -> new RoomRevenueResource(room.roomId(), room.roomNumber(), room.amount(), room.payments())).toList()),
                new OccupancyResource(occupancy.rooms(), occupancy.nights(), occupancy.soldRoomNights(), occupancy.availableRoomNights(),
                        occupancy.rate(), occupancy.byDay().stream()
                        .map(day -> new DailyOccupancyResource(day.date(), day.occupiedRooms(), day.rate())).toList()),
                overview.arrivalsToday().stream()
                        .map(arrival -> new ArrivalResource(arrival.bookingId(), arrival.code(), arrival.guestName(), arrival.roomId(),
                                arrival.roomNumber(), arrival.status(), arrival.checkOutDate())).toList(),
                overview.roomsByStatus().stream()
                        .map(status -> new RoomStatusResource(status.status(), status.count(), status.roomNumbers())).toList());
    }
}
