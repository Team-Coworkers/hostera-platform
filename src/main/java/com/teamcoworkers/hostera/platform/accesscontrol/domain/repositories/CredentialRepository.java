package com.teamcoworkers.hostera.platform.accesscontrol.domain.repositories;

import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.aggregates.Credential;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.valueobjects.CardId;

import java.util.List;
import java.util.Optional;

/** Domain repository of {@link Credential} aggregates. */
public interface CredentialRepository {
    Optional<Credential> findById(Long id);
    /** @return the credentials of the property, the newest first */
    List<Credential> findAllByPropertyId(Long propertyId);
    List<Credential> findAllByPropertyIdAndCardId(Long propertyId, CardId cardId);
    List<Credential> findAllByStaffMemberId(Long staffMemberId);
    List<Credential> findAllByBookingId(Long bookingId);
    Credential save(Credential credential);
    long count();
}
