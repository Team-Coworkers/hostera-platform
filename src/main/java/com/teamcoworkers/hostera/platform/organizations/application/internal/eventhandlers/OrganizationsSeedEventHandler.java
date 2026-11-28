package com.teamcoworkers.hostera.platform.organizations.application.internal.eventhandlers;

import com.teamcoworkers.hostera.platform.organizations.domain.model.aggregates.Property;
import com.teamcoworkers.hostera.platform.organizations.domain.model.aggregates.StaffMember;
import com.teamcoworkers.hostera.platform.organizations.domain.model.valueobjects.CurrencyCode;
import com.teamcoworkers.hostera.platform.organizations.domain.repositories.PropertyRepository;
import com.teamcoworkers.hostera.platform.organizations.domain.repositories.StaffMemberRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.core.annotation.Order;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

/**
 * Loads the demonstration properties and staff of the Hostera frontend on an empty database, so
 * the deployed application does not start empty. The rows keep the order of {@code server/db.json}
 * of the frontend, so their generated identifiers match the ones the other contexts reference.
 */
@Service
public class OrganizationsSeedEventHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(OrganizationsSeedEventHandler.class);

    private static final long SECOND_ORGANIZATION_ID = 2L;

    private final PropertyRepository propertyRepository;
    private final StaffMemberRepository staffMemberRepository;
    private final boolean seedEnabled;

    public OrganizationsSeedEventHandler(PropertyRepository propertyRepository,
                                         StaffMemberRepository staffMemberRepository,
                                         @Value("${app.seed.enabled:true}") boolean seedEnabled) {
        this.propertyRepository = propertyRepository;
        this.staffMemberRepository = staffMemberRepository;
        this.seedEnabled = seedEnabled;
    }

    @Order(10)
    @EventListener
    public void on(ApplicationReadyEvent event) {
        if (!seedEnabled) return;
        if (propertyRepository.count() > 0) {
            seedSecondOrganization();
            return;
        }
        var pen = new CurrencyCode("PEN");
        propertyRepository.save(new Property(1L, "Cartagena 04", "Cartagena", pen));
        propertyRepository.save(new Property(1L, "Lima 01", "Lima", pen));
        String[][] staff = {
                {"1", "Lucía Martín", "Operations manager"},
                {"1", "Andrés León", "Maintenance technician"},
                {"1", "Rosa Pérez", "Housekeeping supervisor"},
                {"1", "Jorge Salas", "Front desk agent"},
                {"1", "Diana Flores", "Night auditor"},
                {"1", "Pedro Rivas", "Housekeeping attendant"},
                {"2", "Carla Núñez", "Front desk agent"},
                {"2", "Miguel Ortiz", "Housekeeping attendant"},
        };
        for (var row : staff) staffMemberRepository.save(new StaffMember(Long.valueOf(row[0]), row[1], row[2]));
        LOGGER.info("Seeded {} properties and {} staff members", 2, staff.length);
        seedSecondOrganization();
    }

    /**
     * Loads the property of the second demonstration organization, which shows that the users of an
     * organization only reach their own properties. It is added once, also to a database that already
     * had the first properties.
     */
    private void seedSecondOrganization() {
        if (propertyRepository.existsByOrganizationIdAndName(SECOND_ORGANIZATION_ID, "Arequipa 01")) return;
        var property = propertyRepository.save(new Property(SECOND_ORGANIZATION_ID, "Arequipa 01", "Arequipa", new CurrencyCode("PEN")));
        String[][] staff = {
                {"Silvia Cárdenas", "Operations manager"},
                {"Raúl Mamani", "Front desk agent"},
                {"Teresa Apaza", "Housekeeping attendant"},
        };
        for (var row : staff) staffMemberRepository.save(new StaffMember(property.getId(), row[0], row[1]));
        LOGGER.info("Seeded the property {} of organization {} with {} staff members", property.getName(),
                SECOND_ORGANIZATION_ID, staff.length);
    }
}
