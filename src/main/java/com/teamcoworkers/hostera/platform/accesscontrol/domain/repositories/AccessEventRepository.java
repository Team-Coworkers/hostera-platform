package com.teamcoworkers.hostera.platform.accesscontrol.domain.repositories;

import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.aggregates.AccessEvent;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.queries.AccessEventCriteria;

import java.util.List;
import java.util.Optional;

/** Domain repository of {@link AccessEvent} aggregates. */
public interface AccessEventRepository {
    Optional<AccessEvent> findById(Long id);
    /** @return one page of the matching events, the newest first; pages start at 1 */
    List<AccessEvent> findAllMatching(AccessEventCriteria criteria, int page, int pageSize);
    long countMatching(AccessEventCriteria criteria);
    AccessEvent save(AccessEvent accessEvent);
    long count();
}
