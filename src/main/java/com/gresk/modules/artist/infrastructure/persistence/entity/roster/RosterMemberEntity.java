package com.gresk.modules.artist.infrastructure.persistence.entity.roster;

import com.gresk.modules.artist.domain.model.roster.ContactRole;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "roster_member")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class RosterMemberEntity {

    @Id
    private UUID id;

    @Column(name = "artist_id", nullable = false, updatable = false)
    private UUID artistId;

    @Column(name = "promoter_id", nullable = false, updatable = false)
    private UUID promoterId;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ContactRole role;

    @Column(nullable = false, length = 30)
    private String phone;

    private String email;

    @Column(name = "billing_legal_name")
    private String billingLegalName;

    @Column(name = "billing_tax_id")
    private String billingTaxId;

    @Column(name = "billing_address")
    private String billingAddress;

    @Column(name = "billing_iban")
    private String billingIban;

    @Column(name = "is_primary", nullable = false)
    private boolean primaryContact;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(nullable = false)
    private Long version;

    public void update(RosterMemberEntity changed) {
        name = changed.name;
        role = changed.role;
        phone = changed.phone;
        email = changed.email;
        billingLegalName = changed.billingLegalName;
        billingTaxId = changed.billingTaxId;
        billingAddress = changed.billingAddress;
        billingIban = changed.billingIban;
        primaryContact = changed.primaryContact;
        active = changed.active;
        updatedAt = changed.updatedAt;
    }
}
