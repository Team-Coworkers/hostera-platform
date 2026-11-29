package com.teamcoworkers.hostera.platform.bookings.infrastructure.persistence.jpa.adapters;

import com.teamcoworkers.hostera.platform.bookings.domain.model.aggregates.Booking;
import com.teamcoworkers.hostera.platform.bookings.domain.model.events.BookingCreatedEvent;
import com.teamcoworkers.hostera.platform.bookings.domain.model.queries.BookingCriteria;
import com.teamcoworkers.hostera.platform.bookings.domain.model.valueobjects.BookingStatus;
import com.teamcoworkers.hostera.platform.bookings.domain.repositories.BookingRepository;
import com.teamcoworkers.hostera.platform.bookings.infrastructure.persistence.jpa.assemblers.BookingPersistenceAssembler;
import com.teamcoworkers.hostera.platform.bookings.infrastructure.persistence.jpa.entities.BookingPersistenceEntity;
import com.teamcoworkers.hostera.platform.bookings.infrastructure.persistence.jpa.repositories.BookingPersistenceRepository;
import org.springframework.context.ApplicationEventPublisher;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Repository adapter that bridges the booking domain repository with Spring Data JPA. */
@Repository
public class BookingRepositoryImpl implements BookingRepository {
    private static final Sort BY_ARRIVAL = Sort.by("checkInDate", "code");
    private static final List<String> ROOM_HOLDING_STATUSES = Arrays.stream(BookingStatus.values())
            .filter(BookingStatus::holdsRoom).map(BookingStatus::value).toList();

    private final BookingPersistenceRepository persistenceRepository;
    private final ApplicationEventPublisher eventPublisher;

    public BookingRepositoryImpl(BookingPersistenceRepository persistenceRepository, ApplicationEventPublisher eventPublisher) {
        this.persistenceRepository = persistenceRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public Optional<Booking> findById(Long id) {
        return persistenceRepository.findById(id).map(BookingPersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public List<Booking> findAllMatching(BookingCriteria criteria, Integer page, int pageSize) {
        var entities = page == null
                ? persistenceRepository.findAll(matching(criteria), BY_ARRIVAL)
                : persistenceRepository.findAll(matching(criteria), PageRequest.of(page - 1, pageSize, BY_ARRIVAL)).getContent();
        return entities.stream().map(BookingPersistenceAssembler::toDomainFromPersistence).toList();
    }

    @Override
    public long countMatching(BookingCriteria criteria) {
        return persistenceRepository.count(matching(criteria));
    }

    @Override
    public int findLatestCodeNumberByPropertyId(Long propertyId) {
        return persistenceRepository.findCodesByPropertyId(propertyId).stream().mapToInt(Booking::numberOf).max().orElse(0);
    }

    @Override
    public boolean existsRoomHold(Long roomId, LocalDate checkInDate, LocalDate checkOutDate, Long excludedBookingId) {
        return persistenceRepository.existsRoomHold(roomId, checkInDate, checkOutDate, excludedBookingId, ROOM_HOLDING_STATUSES);
    }

    @Override
    public List<Booking> findRoomHolds(Long propertyId, LocalDate from, LocalDate to, Long roomId) {
        return persistenceRepository.findRoomHolds(propertyId, from, to, ROOM_HOLDING_STATUSES).stream()
                .filter(entity -> roomId == null || roomId.equals(entity.getRoomId()))
                .map(BookingPersistenceAssembler::toDomainFromPersistence).toList();
    }

    @Override
    public Booking save(Booking booking) {
        var isNew = booking.getId() == null;
        var saved = persistenceRepository.saveAndFlush(BookingPersistenceAssembler.toPersistenceFromDomain(booking));
        booking.assignId(saved.getId());
        // The creation event only knows the id once the booking is saved
        booking.domainEvents().forEach(event -> eventPublisher.publishEvent(
                isNew && event instanceof BookingCreatedEvent created ? new BookingCreatedEvent(saved.getId(), created.notifyGuest()) : event));
        booking.clearDomainEvents();
        return BookingPersistenceAssembler.toDomainFromPersistence(saved);
    }

    @Override
    public long count() {
        return persistenceRepository.count();
    }

    private static Specification<BookingPersistenceEntity> matching(BookingCriteria criteria) {
        return (root, query, builder) -> {
            var predicates = new ArrayList<Predicate>();
            predicates.add(builder.equal(root.get("propertyId"), criteria.propertyId()));
            if (criteria.status() != null) predicates.add(builder.equal(root.get("status"), criteria.status().value()));
            if (criteria.roomId() != null) predicates.add(builder.equal(root.get("roomId"), criteria.roomId()));
            if (criteria.from() != null) predicates.add(builder.greaterThan(root.get("checkOutDate"), criteria.from()));
            if (criteria.to() != null) predicates.add(builder.lessThanOrEqualTo(root.get("checkInDate"), criteria.to()));
            if (criteria.search() != null && !criteria.search().isBlank()) {
                var pattern = "%" + criteria.search().trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(builder.or(builder.like(builder.lower(root.get("guestName")), pattern),
                        builder.like(builder.lower(root.get("code")), pattern)));
            }
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
