package com.teamcoworkers.hostera.platform.accesscontrol.infrastructure.persistence.jpa.adapters;

import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.aggregates.AccessEvent;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.queries.AccessEventCriteria;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.repositories.AccessEventRepository;
import com.teamcoworkers.hostera.platform.accesscontrol.infrastructure.persistence.jpa.assemblers.AccessEventPersistenceAssembler;
import com.teamcoworkers.hostera.platform.accesscontrol.infrastructure.persistence.jpa.entities.AccessEventPersistenceEntity;
import com.teamcoworkers.hostera.platform.accesscontrol.infrastructure.persistence.jpa.repositories.AccessEventPersistenceRepository;
import com.teamcoworkers.hostera.platform.shared.infrastructure.events.DomainEventPublisher;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Repository adapter that bridges the access event domain repository with Spring Data JPA. */
@Repository
public class AccessEventRepositoryImpl implements AccessEventRepository {
    private static final Sort NEWEST_FIRST = Sort.by(Sort.Order.desc("occurredAt"), Sort.Order.desc("id"));

    private final AccessEventPersistenceRepository persistenceRepository;
    private final DomainEventPublisher domainEventPublisher;

    public AccessEventRepositoryImpl(AccessEventPersistenceRepository persistenceRepository, DomainEventPublisher domainEventPublisher) {
        this.persistenceRepository = persistenceRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    public Optional<AccessEvent> findById(Long id) {
        return persistenceRepository.findById(id).map(AccessEventPersistenceAssembler::toDomainFromPersistence);
    }

    @Override
    public List<AccessEvent> findAllMatching(AccessEventCriteria criteria, int page, int pageSize) {
        return persistenceRepository.findAll(matching(criteria), PageRequest.of(page - 1, pageSize, NEWEST_FIRST)).stream()
                .map(AccessEventPersistenceAssembler::toDomainFromPersistence).toList();
    }

    @Override
    public long countMatching(AccessEventCriteria criteria) {
        return persistenceRepository.count(matching(criteria));
    }

    @Override
    public AccessEvent save(AccessEvent accessEvent) {
        var saved = persistenceRepository.save(AccessEventPersistenceAssembler.toPersistenceFromDomain(accessEvent));
        domainEventPublisher.publishAndClearEvents(accessEvent);
        return AccessEventPersistenceAssembler.toDomainFromPersistence(saved);
    }

    @Override
    public long count() {
        return persistenceRepository.count();
    }

    private static Specification<AccessEventPersistenceEntity> matching(AccessEventCriteria criteria) {
        return (root, query, builder) -> {
            var predicates = new ArrayList<Predicate>();
            predicates.add(builder.equal(root.get("propertyId"), criteria.propertyId()));
            if (criteria.from() != null) predicates.add(builder.greaterThanOrEqualTo(root.get("occurredAt"), criteria.from()));
            if (criteria.to() != null) predicates.add(builder.lessThanOrEqualTo(root.get("occurredAt"), criteria.to()));
            if (criteria.result() != null) predicates.add(builder.equal(root.get("result"), criteria.result().value()));
            if (criteria.holderName() != null && !criteria.holderName().isBlank())
                predicates.add(builder.like(builder.lower(root.get("holderName")),
                        "%" + criteria.holderName().trim().toLowerCase(Locale.ROOT) + "%"));
            if (criteria.credentialId() != null) predicates.add(builder.equal(root.get("credentialId"), criteria.credentialId()));
            if (criteria.cardId() != null) predicates.add(builder.equal(root.get("cardId"), criteria.cardId()));
            if (criteria.accessPoint() != null) predicates.add(builder.equal(root.get("accessPoint"), criteria.accessPoint().value()));
            if (criteria.roomId() != null) predicates.add(builder.equal(root.get("roomId"), criteria.roomId()));
            return builder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
