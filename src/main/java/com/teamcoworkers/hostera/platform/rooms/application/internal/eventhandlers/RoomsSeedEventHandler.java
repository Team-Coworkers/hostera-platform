package com.teamcoworkers.hostera.platform.rooms.application.internal.eventhandlers;

import com.teamcoworkers.hostera.platform.organizations.interfaces.acl.OrganizationsContextFacade;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.DailyRate;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.RatePlan;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.Room;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.RoomType;
import com.teamcoworkers.hostera.platform.rooms.domain.model.aggregates.StatusPeriod;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.ActivationStatus;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.DateRange;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.IncludedServices;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.NightlyRate;
import com.teamcoworkers.hostera.platform.rooms.domain.model.valueobjects.OperationalStatus;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.DailyRateRepository;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RatePlanRepository;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RoomRepository;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RoomTypeRepository;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.StatusPeriodRepository;
import com.teamcoworkers.hostera.platform.shared.application.internal.outboundservices.PropertyClock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Loads the demonstration room types, rooms, rate plans, daily rates and status periods on an
 * empty database, so the deployed application does not start empty. The dates are relative to
 * today in the time zone of the properties, so the calendar always shows a current week. It runs
 * after the organizations seed.
 * <p>
 * The rows of Cartagena 04 and Lima 01 come first and those of Arequipa 01, the property of the
 * second organization, last; Arequipa 01 is also loaded on a database that already had the first
 * two properties.
 * </p>
 */
@Service
public class RoomsSeedEventHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(RoomsSeedEventHandler.class);
    private static final String AREQUIPA = "Arequipa 01";

    private final RoomTypeRepository roomTypeRepository;
    private final RoomRepository roomRepository;
    private final RatePlanRepository ratePlanRepository;
    private final DailyRateRepository dailyRateRepository;
    private final StatusPeriodRepository statusPeriodRepository;
    private final OrganizationsContextFacade organizationsContextFacade;
    private final PropertyClock propertyClock;
    private final boolean seedEnabled;

    private final Map<String, Long> roomTypeIds = new HashMap<>();
    private final Map<String, Long> roomIds = new HashMap<>();
    private final Map<String, Long> ratePlanIds = new HashMap<>();

    public RoomsSeedEventHandler(RoomTypeRepository roomTypeRepository, RoomRepository roomRepository,
                                 RatePlanRepository ratePlanRepository, DailyRateRepository dailyRateRepository,
                                 StatusPeriodRepository statusPeriodRepository, OrganizationsContextFacade organizationsContextFacade,
                                 PropertyClock propertyClock, @Value("${app.seed.enabled:true}") boolean seedEnabled) {
        this.roomTypeRepository = roomTypeRepository;
        this.roomRepository = roomRepository;
        this.ratePlanRepository = ratePlanRepository;
        this.dailyRateRepository = dailyRateRepository;
        this.statusPeriodRepository = statusPeriodRepository;
        this.organizationsContextFacade = organizationsContextFacade;
        this.propertyClock = propertyClock;
        this.seedEnabled = seedEnabled;
    }

    @Order(20)
    @EventListener
    public void on(ApplicationReadyEvent event) {
        if (!seedEnabled) return;
        try {
            var arequipa = organizationsContextFacade.fetchPropertySummariesByOrganizationId(2L).stream()
                    .filter(property -> AREQUIPA.equals(property.name())).findFirst().map(property -> property.id());
            Map<Long, Long> properties = new HashMap<>();
            if (roomTypeRepository.count() == 0) {
                properties.put(1L, 1L);
                properties.put(2L, 2L);
            }
            arequipa.filter(id -> roomTypeRepository.findAllByPropertyId(id).isEmpty()).ifPresent(id -> properties.put(3L, id));
            if (properties.isEmpty()) return;
            seedRoomTypes(properties);
            seedRooms(properties);
            seedRatePlans(properties);
            var dailyRates = seedDailyRates(properties);
            seedStatusPeriods(properties);
            LOGGER.info("Seeded the rooms of {} properties with {} daily rates around {}", properties.size(), dailyRates,
                    propertyClock.today());
        } catch (RuntimeException exception) {
            LOGGER.warn("The rooms seed stopped: {}", exception.getMessage());
        }
    }

    private static String key(long slot, String name) {
        return slot + "/" + name;
    }

    private void seedRoomTypes(Map<Long, Long> properties) {
        // property slot, name, capacity, bed configuration, base nightly rate
        String[][] roomTypes = {
                {"1", "Standard", "2", "1 queen", "180"}, {"1", "Twin", "2", "2 single", "200"},
                {"1", "Deluxe", "4", "1 king + sofa bed", "290"}, {"1", "Suite", "4", "1 king + sofa bed", "420"},
                {"1", "Family", "5", "2 double + 1 single", "340"}, {"2", "Standard", "2", "1 queen", "150"},
                {"2", "Deluxe", "3", "1 king + 1 single", "240"}, {"3", "Standard", "2", "1 queen", "160"},
                {"3", "Deluxe", "3", "1 king + 1 single", "230"},
        };
        for (var row : roomTypes) {
            var slot = Long.parseLong(row[0]);
            if (!properties.containsKey(slot)) continue;
            var roomType = roomTypeRepository.save(new RoomType(properties.get(slot), row[1], Integer.valueOf(row[2]), row[3],
                    new NightlyRate(new BigDecimal(row[4]))));
            roomTypeIds.put(key(slot, row[1]), roomType.getId());
        }
    }

    private void seedRooms(Map<Long, Long> properties) {
        // property slot, number, room type, floor
        String[][] rooms = {
                {"1", "201", "Standard", "2"}, {"1", "203", "Twin", "2"}, {"1", "210", "Standard", "2"}, {"1", "214", "Twin", "2"},
                {"1", "301", "Standard", "3"}, {"1", "305", "Deluxe", "3"}, {"1", "308", "Twin", "3"}, {"1", "312", "Standard", "3"},
                {"1", "402", "Standard", "4"}, {"1", "407", "Twin", "4"}, {"1", "410", "Deluxe", "4"}, {"1", "412", "Standard", "4"},
                {"1", "501", "Standard", "5"}, {"1", "507", "Deluxe", "5"}, {"1", "509", "Family", "5"}, {"1", "601", "Suite", "6"},
                {"1", "608", "Suite", "6"}, {"2", "101", "Standard", "1"}, {"2", "102", "Standard", "1"}, {"2", "103", "Deluxe", "1"},
                {"2", "201", "Standard", "2"}, {"2", "202", "Deluxe", "2"}, {"3", "101", "Standard", "1"}, {"3", "102", "Standard", "1"},
                {"3", "103", "Deluxe", "1"}, {"3", "201", "Standard", "2"}, {"3", "202", "Deluxe", "2"},
        };
        for (var row : rooms) {
            var slot = Long.parseLong(row[0]);
            if (!properties.containsKey(slot)) continue;
            var room = roomRepository.save(new Room(properties.get(slot), row[1], roomTypeIds.get(key(slot, row[2])), Integer.valueOf(row[3])));
            roomIds.put(key(slot, row[1]), room.getId());
        }
        // The Family type keeps its room but no longer takes new ones
        if (properties.containsKey(1L))
            roomTypeRepository.findById(roomTypeIds.get(key(1, "Family"))).ifPresent(family -> roomTypeRepository.save(
                    family.updateInformation(family.getName(), family.getCapacity(), family.getBedConfiguration(),
                            family.getBaseNightlyRate(), ActivationStatus.INACTIVE)));
    }

    private void seedRatePlans(Map<Long, Long> properties) {
        // property slot, name, refundable, cancellation policy, included service, room types (separated by ;), status
        String[][] ratePlans = {
                {"1", "Flexible", "true", "Free cancellation until 24 hours before arrival", "room-only", "", "active"},
                {"1", "Breakfast included", "true", "Free cancellation until 48 hours before arrival", "breakfast-included", "", "active"},
                {"1", "Non-refundable", "false", "", "room-only", "", "active"},
                {"1", "Honeymoon", "true", "Free cancellation until 7 days before arrival", "half-board", "Suite", "active"},
                {"1", "Summer 2026", "true", "Free cancellation until 72 hours before arrival", "breakfast-included", "Standard;Twin;Deluxe", "inactive"},
                {"2", "Flexible", "true", "Free cancellation until 24 hours before arrival", "room-only", "", "active"},
                {"3", "Flexible", "true", "Free cancellation until 24 hours before arrival", "room-only", "", "active"},
                {"3", "Breakfast included", "true", "Free cancellation until 48 hours before arrival", "breakfast-included", "", "active"},
        };
        for (var row : ratePlans) {
            var slot = Long.parseLong(row[0]);
            if (!properties.containsKey(slot)) continue;
            List<Long> roomTypes = row[5].isEmpty() ? List.of()
                    : Arrays.stream(row[5].split(";")).map(name -> roomTypeIds.get(key(slot, name))).toList();
            var ratePlan = new RatePlan(properties.get(slot), row[1], Boolean.parseBoolean(row[2]), row[3],
                    List.of(IncludedServices.fromValue(row[4])), roomTypes);
            if ("inactive".equals(row[6]))
                ratePlan.updateConditions(ratePlan.getName(), ratePlan.isRefundable(), ratePlan.getCancellationPolicy(),
                        ratePlan.getIncludedServices(), ratePlan.getRoomTypeIds(), ActivationStatus.INACTIVE);
            ratePlanIds.put(key(slot, row[1]), ratePlanRepository.save(ratePlan).getId());
        }
    }

    /** Weekend nights cost more under the flexible plans, five weeks back and ahead. */
    private int seedDailyRates(Map<Long, Long> properties) {
        // property slot, room type, weekend rate
        String[][] weekendRates = {{"1", "Standard", "210"}, {"1", "Twin", "230"}, {"2", "Standard", "170"}, {"3", "Standard", "185"}};
        var count = 0;
        var today = propertyClock.today();
        for (var night = today.minusDays(35); !night.isAfter(today.plusDays(35)); night = night.plusDays(1)) {
            if (night.getDayOfWeek() != DayOfWeek.FRIDAY && night.getDayOfWeek() != DayOfWeek.SATURDAY) continue;
            for (var row : weekendRates) {
                var slot = Long.parseLong(row[0]);
                if (!properties.containsKey(slot)) continue;
                dailyRateRepository.save(new DailyRate(properties.get(slot), ratePlanIds.get(key(slot, "Flexible")),
                        roomTypeIds.get(key(slot, row[1])), night, new NightlyRate(new BigDecimal(row[2]))));
                count++;
            }
        }
        return count;
    }

    private void seedStatusPeriods(Map<Long, Long> properties) {
        // property slot, room, status, first day and last day from today, reason
        String[][] statusPeriods = {
                {"1", "507", "out-of-service", "0", "2", "Air conditioning maintenance"},
                {"1", "509", "out-of-service", "-5", "20", "Renovation"},
                {"1", "210", "needs-cleaning", "0", "0", "Deep cleaning after checkout"},
                {"1", "608", "needs-cleaning", "0", "0", "Deep cleaning after checkout"},
                {"1", "308", "blocked", "7", "9", "Held for a corporate group"},
                {"1", "407", "blocked", "6", "7", "Staff training"},
                {"2", "201", "blocked", "1", "3", "Owner use"},
                {"3", "102", "blocked", "8", "9", "Owner use"},
        };
        var today = propertyClock.today();
        for (var row : statusPeriods) {
            var slot = Long.parseLong(row[0]);
            if (!properties.containsKey(slot)) continue;
            statusPeriodRepository.save(new StatusPeriod(properties.get(slot), roomIds.get(key(slot, row[1])),
                    OperationalStatus.fromValue(row[2]),
                    new DateRange(today.plusDays(Long.parseLong(row[3])), today.plusDays(Long.parseLong(row[4]))), row[5]));
        }
    }
}
