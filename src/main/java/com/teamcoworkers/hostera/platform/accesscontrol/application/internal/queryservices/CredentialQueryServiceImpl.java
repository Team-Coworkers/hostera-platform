package com.teamcoworkers.hostera.platform.accesscontrol.application.internal.queryservices;

import com.teamcoworkers.hostera.platform.accesscontrol.application.queries.GetAllCredentialsByPropertyIdQuery;
import com.teamcoworkers.hostera.platform.accesscontrol.application.queries.GetCredentialByIdQuery;
import com.teamcoworkers.hostera.platform.accesscontrol.application.queryservices.CredentialQueryService;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.model.aggregates.Credential;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.repositories.CredentialRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CredentialQueryServiceImpl implements CredentialQueryService {
    private final CredentialRepository credentialRepository;

    public CredentialQueryServiceImpl(CredentialRepository credentialRepository) {
        this.credentialRepository = credentialRepository;
    }

    @Override
    public List<Credential> handle(GetAllCredentialsByPropertyIdQuery query) {
        return credentialRepository.findAllByPropertyId(query.propertyId());
    }

    @Override
    public Optional<Credential> handle(GetCredentialByIdQuery query) {
        return credentialRepository.findById(query.credentialId());
    }
}
