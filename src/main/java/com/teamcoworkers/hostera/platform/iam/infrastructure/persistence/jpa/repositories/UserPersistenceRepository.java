package com.teamcoworkers.hostera.platform.iam.infrastructure.persistence.jpa.repositories;

import com.teamcoworkers.hostera.platform.iam.infrastructure.persistence.jpa.entities.UserPersistenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserPersistenceRepository extends JpaRepository<UserPersistenceEntity, Long> {
    Optional<UserPersistenceEntity> findByUsername(String username);

    boolean existsByUsername(String username);

    List<UserPersistenceEntity> findAllByOrganizationIdOrderByIdAsc(Long organizationId);

    @Query("select coalesce(max(u.organizationId), 0) from UserPersistenceEntity u")
    long findLatestOrganizationId();
}
