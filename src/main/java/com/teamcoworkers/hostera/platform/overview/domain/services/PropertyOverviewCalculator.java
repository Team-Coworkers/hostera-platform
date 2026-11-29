package com.teamcoworkers.hostera.platform.overview.domain.services;

import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.OverviewFacts.PaymentFact;
import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.OverviewFacts.RoomFact;
import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.OverviewFacts.StayFact;
import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.PropertyOverview;
import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.PropertyOverview.Arrival;
import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.PropertyOverview.DailyOccupancy;
import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.PropertyOverview.Occupancy;
import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.PropertyOverview.RoomRevenue;
import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.PropertyOverview.RoomStatusCount;
import com.teamcoworkers.hostera.platform.overview.domain.model.valueobjects.ReportingPeriod;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Domain service that builds the overview of a property from the facts of the other contexts.
 * <ul>
 *     <li>Revenue: the payments received in the period, added up per room of their booking.</li>
 *     <li>Occupancy: the nights of the period on which a booking that is not cancelled or a no-show
 *     occupies a room, over the rooms of the property times the nights of the period.</li>
 *     <li>Arrivals: the bookings that arrive today and are pending, confirmed or already checked in.</li>
 *     <li>Rooms by status: the rooms of each status of the availability calendar today.</li>
 * </ul>
 */
public final class PropertyOverviewCalculator {
    /** Statuses of the availability calendar, in the order in which the overview lists them. */
    public static final List<String> ROOM_STATUSES = List.of("available", "booked", "occupied", "needs-cleaning", "blocked", "out-of-service");

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private PropertyOverviewCalculator() {
    }

    public static PropertyOverview calculate(Long propertyId, String propertyName, String currency, ReportingPeriod period,
                                             LocalDate today, List<RoomFact> rooms, List<StayFact> stays,
                                             List<PaymentFact> payments) {
        var revenueByRoom = revenueByRoom(rooms, payments);
        var totalRevenue = revenueByRoom.stream().map(RoomRevenue::amount).reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        return new PropertyOverview(propertyId, propertyName, currency, period, today, totalRevenue, revenueByRoom,
                occupancy(period, rooms.size(), stays), arrivals(today, rooms, stays), roomsByStatus(rooms));
    }

    /** @return the money received per room, every room of the property included, ordered by room number */
    public static List<RoomRevenue> revenueByRoom(List<RoomFact> rooms, List<PaymentFact> payments) {
        var byRoom = payments.stream().filter(payment -> payment.roomId() != null)
                .collect(Collectors.groupingBy(PaymentFact::roomId));
        var numbers = rooms.stream().collect(Collectors.toMap(RoomFact::roomId, RoomFact::number, (a, b) -> a, LinkedHashMap::new));
        byRoom.keySet().forEach(roomId -> numbers.putIfAbsent(roomId, ""));
        return numbers.entrySet().stream()
                .map(room -> {
                    var roomPayments = byRoom.getOrDefault(room.getKey(), List.of());
                    var amount = roomPayments.stream().map(PaymentFact::amount).reduce(BigDecimal.ZERO, BigDecimal::add)
                            .setScale(2, RoundingMode.HALF_UP);
                    return new RoomRevenue(room.getKey(), room.getValue(), amount, roomPayments.size());
                })
                .sorted(Comparator.comparing(RoomRevenue::roomNumber).thenComparing(RoomRevenue::roomId))
                .toList();
    }

    /** @return the room nights sold over the room nights available in the period, in total and per day */
    public static Occupancy occupancy(ReportingPeriod period, int roomCount, List<StayFact> stays) {
        var occupying = stays.stream().filter(StayFact::occupiesRoom).toList();
        var byDay = new ArrayList<DailyOccupancy>();
        var sold = 0;
        for (var date : period.dates()) {
            var occupiedRooms = (int) occupying.stream().filter(stay -> stay.coversNight(date))
                    .map(StayFact::roomId).filter(Objects::nonNull).distinct().count();
            occupiedRooms = Math.min(occupiedRooms, roomCount);
            sold += occupiedRooms;
            byDay.add(new DailyOccupancy(date, occupiedRooms, percentage(occupiedRooms, roomCount)));
        }
        var available = roomCount * period.days();
        return new Occupancy(roomCount, period.days(), sold, available, percentage(sold, available), List.copyOf(byDay));
    }

    /** @return the guests that arrive on the date, ordered by booking code */
    public static List<Arrival> arrivals(LocalDate today, List<RoomFact> rooms, List<StayFact> stays) {
        Map<Long, String> numbers = rooms.stream().collect(Collectors.toMap(RoomFact::roomId, RoomFact::number, (a, b) -> a));
        return stays.stream().filter(stay -> stay.arrivesOn(today))
                .sorted(Comparator.comparing(StayFact::code))
                .map(stay -> new Arrival(stay.bookingId(), stay.code(), stay.guestName(), stay.roomId(),
                        numbers.getOrDefault(stay.roomId(), ""), stay.status(), stay.checkOutDate()))
                .toList();
    }

    /** @return how many rooms have each status today, with every status listed even when no room has it */
    public static List<RoomStatusCount> roomsByStatus(List<RoomFact> rooms) {
        var byStatus = rooms.stream().collect(Collectors.groupingBy(RoomFact::statusToday, LinkedHashMap::new,
                Collectors.mapping(Function.identity(), Collectors.toList())));
        var statuses = new ArrayList<>(ROOM_STATUSES);
        byStatus.keySet().stream().filter(status -> !statuses.contains(status)).forEach(statuses::add);
        return statuses.stream().map(status -> {
            var numbers = byStatus.getOrDefault(status, List.of()).stream().map(RoomFact::number).sorted().toList();
            return new RoomStatusCount(status, numbers.size(), numbers);
        }).toList();
    }

    private static BigDecimal percentage(int part, int whole) {
        if (whole <= 0) return BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP);
        return BigDecimal.valueOf(part).multiply(HUNDRED).divide(BigDecimal.valueOf(whole), 1, RoundingMode.HALF_UP);
    }
}
