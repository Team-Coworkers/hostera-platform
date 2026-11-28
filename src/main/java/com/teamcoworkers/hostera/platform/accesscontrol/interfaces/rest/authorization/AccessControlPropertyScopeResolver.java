package com.teamcoworkers.hostera.platform.accesscontrol.interfaces.rest.authorization;

import com.teamcoworkers.hostera.platform.accesscontrol.application.errors.AccessEventError;
import com.teamcoworkers.hostera.platform.accesscontrol.application.errors.CredentialError;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.repositories.AccessEventRepository;
import com.teamcoworkers.hostera.platform.accesscontrol.domain.repositories.CredentialRepository;
import com.teamcoworkers.hostera.platform.shared.application.errors.ContextError;
import com.teamcoworkers.hostera.platform.shared.infrastructure.authorization.PropertyScopeResolver;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;

/** Resolves the property of the path variables {@code credentialId} and {@code accessEventId}. */
@Component
public class AccessControlPropertyScopeResolver implements PropertyScopeResolver {
    private static final String CREDENTIAL_ID = "credentialId";
    private static final String ACCESS_EVENT_ID = "accessEventId";

    private final CredentialRepository credentialRepository;
    private final AccessEventRepository accessEventRepository;

    public AccessControlPropertyScopeResolver(CredentialRepository credentialRepository, AccessEventRepository accessEventRepository) {
        this.credentialRepository = credentialRepository;
        this.accessEventRepository = accessEventRepository;
    }

    @Override
    public Set<String> routeKeys() {
        return Set.of(CREDENTIAL_ID, ACCESS_EVENT_ID);
    }

    @Override
    public Optional<Long> findPropertyId(String routeKey, Long id) {
        return CREDENTIAL_ID.equals(routeKey)
                ? credentialRepository.findById(id).map(credential -> credential.getPropertyId())
                : accessEventRepository.findById(id).map(event -> event.getPropertyId());
    }

    @Override
    public ContextError notFoundError(String routeKey) {
        return CREDENTIAL_ID.equals(routeKey) ? CredentialError.CREDENTIAL_NOT_FOUND : AccessEventError.ACCESS_EVENT_NOT_FOUND;
    }
}
