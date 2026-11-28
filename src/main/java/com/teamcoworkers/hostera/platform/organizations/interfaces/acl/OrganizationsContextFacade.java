package com.teamcoworkers.hostera.platform.organizations.interfaces.acl;

import com.teamcoworkers.hostera.platform.organizations.domain.model.aggregates.Property;
import com.teamcoworkers.hostera.platform.organizations.domain.repositories.PropertyRepository;
import com.teamcoworkers.hostera.platform.organizations.domain.repositories.StaffMemberRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Anti-corruption layer facade that other bounded contexts use to check properties and staff
 * without depending on the organizations domain model.
 */
@Service
public class OrganizationsContextFacade {
    private final PropertyRepository propertyRepository;
    private final StaffMemberRepository staffMemberRepository;

    public OrganizationsContextFacade(PropertyRepository propertyRepository, StaffMemberRepository staffMemberRepository) {
        this.propertyRepository = propertyRepository;
        this.staffMemberRepository = staffMemberRepository;
    }

    /** @return whether a property with the given id exists */
    public boolean existsPropertyById(Long propertyId) {
        return propertyId != null && propertyRepository.existsById(propertyId);
    }

    /** @return whether the staff member exists and works at the given property */
    public boolean isStaffMemberOfProperty(Long staffMemberId, Long propertyId) {
        return staffMemberId != null && staffMemberRepository.findById(staffMemberId)
                .map(member -> member.getPropertyId().equals(propertyId))
                .orElse(false);
    }

    /** @return the name of the staff member, or empty when it does not exist */
    public Optional<String> fetchStaffMemberName(Long staffMemberId) {
        return staffMemberId == null ? Optional.empty() : staffMemberRepository.findById(staffMemberId).map(member -> member.getName());
    }

    /** @return the organization of the property, or empty when the property does not exist */
    public Optional<Long> fetchOrganizationIdByPropertyId(Long propertyId) {
        return propertyId == null ? Optional.empty() : propertyRepository.findById(propertyId).map(Property::getOrganizationId);
    }

    /** @return the highest organization id among the properties, or 0 without properties */
    public long fetchLatestOrganizationId() {
        return propertyRepository.findAll().stream().mapToLong(Property::getOrganizationId).max().orElse(0L);
    }

    /** @return the summary of the property, or empty when it does not exist */
    public Optional<PropertySummary> fetchPropertySummary(Long propertyId) {
        return propertyId == null ? Optional.empty() : propertyRepository.findById(propertyId).map(OrganizationsContextFacade::summaryOf);
    }

    /** @return the summaries of the properties of the organization, ordered by id */
    public List<PropertySummary> fetchPropertySummariesByOrganizationId(Long organizationId) {
        var properties = organizationId == null ? propertyRepository.findAll() : propertyRepository.findAllByOrganizationId(organizationId);
        return properties.stream().map(OrganizationsContextFacade::summaryOf)
                .sorted(java.util.Comparator.comparing(PropertySummary::id)).toList();
    }

    private static PropertySummary summaryOf(Property property) {
        return new PropertySummary(property.getId(), property.getOrganizationId(), property.getName(), property.getCity(),
                property.getCurrency().code());
    }

    /** What other contexts know about a property. */
    public record PropertySummary(Long id, Long organizationId, String name, String city, String currency) {
    }
}
