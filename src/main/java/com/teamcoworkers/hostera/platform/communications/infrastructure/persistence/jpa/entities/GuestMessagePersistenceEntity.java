package com.teamcoworkers.hostera.platform.communications.infrastructure.persistence.jpa.entities;

import com.teamcoworkers.hostera.platform.shared.infrastructure.persistence.jpa.entities.AuditableAbstractPersistenceEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "guest_messages")
@Getter
@Setter
@NoArgsConstructor
public class GuestMessagePersistenceEntity extends AuditableAbstractPersistenceEntity {
    @Column(nullable = false)
    private Long propertyId;
    @Column(nullable = false)
    private Long bookingId;
    private String bookingCode;
    @Column(nullable = false)
    private String template;
    @Column(nullable = false, length = 2)
    private String language;
    @Column(nullable = false)
    private String channel;
    @Column(nullable = false)
    private String recipient;
    @Column(nullable = false, length = 300)
    private String subject;
    @Column(nullable = false, length = 4000)
    private String body;
    @Column(name = "delivery_status", nullable = false)
    private String status;
    @Column(nullable = false)
    private Instant recordedAt;
    private Long recordedBy;
}
