package com.teamcoworkers.hostera.platform.organizations.interfaces.rest.authorization;

import com.teamcoworkers.hostera.platform.organizations.application.errors.OrganizationsError;
import com.teamcoworkers.hostera.platform.organizations.domain.repositories.PropertyRepository;
import com.teamcoworkers.hostera.platform.organizations.domain.repositories.StaffMemberRepository;
import com.teamcoworkers.hostera.platform.shared.application.errors.ContextError;
import com.teamcoworkers.hostera.platform.shared.infrastructure.authorization.PropertyScopeResolver;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;

/** Resolves the property of the path variables {@code propertyId} and {@code staffMemberId}. */
@Component
public class OrganizationsPropertyScopeResolver implements PropertyScopeResolver {
    private static final String PROPERTY_ID = "propertyId";
    private static final String STAFF_MEMBER_ID = "staffMemberId";

    private final PropertyRepository propertyRepository;
    private final StaffMemberRepository staffMemberRepository;

    public OrganizationsPropertyScopeResolver(PropertyRepository propertyRepository, StaffMemberRepository staffMemberRepository) {
        this.propertyRepository = propertyRepository;
        this.staffMemberRepository = staffMemberRepository;
    }

    @Override
    public Set<String> routeKeys() {
        return Set.of(PROPERTY_ID, STAFF_MEMBER_ID);
    }

    @Override
    public Optional<Long> findPropertyId(String routeKey, Long id) {
        return PROPERTY_ID.equalsIgnoreCase(routeKey)
                ? propertyRepository.findById(id).map(property -> property.getId())
                : staffMemberRepository.findById(id).map(member -> member.getPropertyId());
    }

    @Override
    public ContextError notFoundError(String routeKey) {
        return PROPERTY_ID.equalsIgnoreCase(routeKey)
                ? OrganizationsError.PROPERTY_NOT_FOUND : OrganizationsError.STAFF_MEMBER_NOT_FOUND;
    }
}
