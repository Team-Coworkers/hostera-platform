package com.teamcoworkers.hostera.platform.overview.interfaces.rest.resources;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Schema(name = "PropertyOverview", description = "Revenue per room and occupancy over a period, and arrivals and rooms by status today")
public record PropertyOverviewResource(
        @Schema(example = "1") Long propertyId,
        @Schema(example = "Cartagena 04") String propertyName,
        @Schema(example = "PEN") String currency,
        @Schema(description = "First day of the period") LocalDate from,
        @Schema(description = "Last day of the period") LocalDate to,
        @Schema(description = "Current day in the time zone of the properties (America/Lima)") LocalDate today,
        RevenueResource revenue,
        OccupancyResource occupancy,
        @Schema(description = "Guests that arrive today: pending, confirmed or already checked in") List<ArrivalResource> arrivalsToday,
        @Schema(description = "Rooms of each status of the availability calendar today, every status listed") List<RoomStatusResource> roomsByStatus) {

    @Schema(name = "OverviewRevenue", description = "Payments received in the period, per room of their booking")
    public record RevenueResource(@Schema(example = "1250.00") BigDecimal total, List<RoomRevenueResource> byRoom) {
    }

    @Schema(name = "OverviewRoomRevenue")
    public record RoomRevenueResource(@Schema(example = "1") Long roomId, @Schema(example = "201") String roomNumber,
                                      @Schema(example = "390.00") BigDecimal amount, @Schema(example = "2") int payments) {
    }

    @Schema(name = "OverviewOccupancy", description = "Room nights sold over the room nights of the property in the period; cancelled bookings and no-shows do not count")
    public record OccupancyResource(@Schema(example = "14") int rooms, @Schema(example = "7") int nights,
                                    @Schema(example = "61") int soldRoomNights, @Schema(example = "98") int availableRoomNights,
                                    @Schema(description = "Percentage with one decimal", example = "62.2") BigDecimal rate,
                                    List<DailyOccupancyResource> byDay) {
    }

    @Schema(name = "OverviewDailyOccupancy")
    public record DailyOccupancyResource(LocalDate date, @Schema(example = "9") int occupiedRooms,
                                         @Schema(example = "64.3") BigDecimal rate) {
    }

    @Schema(name = "OverviewArrival")
    public record ArrivalResource(@Schema(example = "12") Long bookingId, @Schema(example = "BKG-1032") String code,
                                  @Schema(example = "Elena Ferrer") String guestName, @Schema(example = "6") Long roomId,
                                  @Schema(example = "305") String roomNumber, @Schema(example = "confirmed") String status,
                                  LocalDate checkOutDate) {
    }

    @Schema(name = "OverviewRoomStatus")
    public record RoomStatusResource(@Schema(example = "occupied") String status, @Schema(example = "3") int count,
                                     List<String> roomNumbers) {
    }
}
