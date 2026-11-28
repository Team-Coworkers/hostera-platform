package com.teamcoworkers.hostera.platform.iam.domain.repositories;

import com.teamcoworkers.hostera.platform.iam.domain.model.aggregates.User;

import java.util.List;
import java.util.Optional;

/** Domain repository of {@link User} aggregates. */
public interface UserRepository {
    Optional<User> findById(Long id);
    Optional<User> findByUsername(String username);
    List<User> findAll();
    List<User> findAllByOrganizationId(Long organizationId);
    /** @return the highest organization id among the users, or 0 without users */
    long findLatestOrganizationId();
    User save(User user);
    boolean existsByUsername(String username);
}
