package com.teamcoworkers.hostera.platform.rooms.interfaces.rest.authorization;

import com.teamcoworkers.hostera.platform.rooms.application.errors.RateError;
import com.teamcoworkers.hostera.platform.rooms.application.errors.RoomError;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RatePlanRepository;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RoomRepository;
import com.teamcoworkers.hostera.platform.rooms.domain.repositories.RoomTypeRepository;
import com.teamcoworkers.hostera.platform.shared.application.errors.ContextError;
import com.teamcoworkers.hostera.platform.shared.infrastructure.authorization.PropertyScopeResolver;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;

/** Resolves the property of the path variables {@code roomTypeId}, {@code roomId} and {@code ratePlanId}. */
@Component
public class RoomsPropertyScopeResolver implements PropertyScopeResolver {
    private static final String ROOM_TYPE_ID = "roomTypeId";
    private static final String ROOM_ID = "roomId";
    private static final String RATE_PLAN_ID = "ratePlanId";

    private final RoomTypeRepository roomTypeRepository;
    private final RoomRepository roomRepository;
    private final RatePlanRepository ratePlanRepository;

    public RoomsPropertyScopeResolver(RoomTypeRepository roomTypeRepository, RoomRepository roomRepository,
                                      RatePlanRepository ratePlanRepository) {
        this.roomTypeRepository = roomTypeRepository;
        this.roomRepository = roomRepository;
        this.ratePlanRepository = ratePlanRepository;
    }

    @Override
    public Set<String> routeKeys() {
        return Set.of(ROOM_TYPE_ID, ROOM_ID, RATE_PLAN_ID);
    }

    @Override
    public Optional<Long> findPropertyId(String routeKey, Long id) {
        return switch (routeKey) {
            case ROOM_TYPE_ID -> roomTypeRepository.findById(id).map(roomType -> roomType.getPropertyId());
            case ROOM_ID -> roomRepository.findById(id).map(room -> room.getPropertyId());
            case RATE_PLAN_ID -> ratePlanRepository.findById(id).map(ratePlan -> ratePlan.getPropertyId());
            default -> Optional.empty();
        };
    }

    @Override
    public ContextError notFoundError(String routeKey) {
        return switch (routeKey) {
            case ROOM_TYPE_ID -> RoomError.ROOM_TYPE_NOT_FOUND;
            case RATE_PLAN_ID -> RateError.RATE_PLAN_NOT_FOUND;
            default -> RoomError.ROOM_NOT_FOUND;
        };
    }
}
