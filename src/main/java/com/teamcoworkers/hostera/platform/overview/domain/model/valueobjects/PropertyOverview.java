package com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Overview of a property: the money received per room and the occupancy over a period, and the
 * arrivals and the status of the rooms today, in the time zone of the properties.
 */
public record PropertyOverview(Long propertyId, String propertyName, String currency, ReportingPeriod period, LocalDate today,
                               BigDecimal totalRevenue, List<RoomRevenue> revenueByRoom, Occupancy occupancy,
                               List<Arrival> arrivalsToday, List<RoomStatusCount> roomsByStatus) {

    /** Money received in the period for the bookings of one room. */
    public record RoomRevenue(Long roomId, String roomNumber, BigDecimal amount, int payments) {
    }

    /**
     * Room nights sold over the room nights the property had in the period.
     *
     * @param rate percentage with one decimal
     */
    public record Occupancy(int rooms, int nights, int soldRoomNights, int availableRoomNights, BigDecimal rate,
                            List<DailyOccupancy> byDay) {
    }

    /** Rooms occupied on the night that starts on the date. */
    public record DailyOccupancy(LocalDate date, int occupiedRooms, BigDecimal rate) {
    }

    /** A guest expected today, or already checked in today. */
    public record Arrival(Long bookingId, String code, String guestName, Long roomId, String roomNumber, String status,
                          LocalDate checkOutDate) {
    }

    /** Rooms with one status today. */
    public record RoomStatusCount(String status, int count, List<String> roomNumbers) {
    }
}
