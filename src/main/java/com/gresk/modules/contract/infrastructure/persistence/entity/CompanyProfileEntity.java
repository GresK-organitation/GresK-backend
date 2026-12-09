package com.gresk.modules.contract.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "promoter_company_profiles")
@Getter
@Setter
@NoArgsConstructor
public class CompanyProfileEntity {

    @Id
    @Column(name = "promoter_id", columnDefinition = "UUID", nullable = false)
    private UUID promoterId;

    private String name;

    @Column(name = "tax_id", length = 50)
    private String taxId;

    @Column(length = 500)
    private String address;

    @Column(name = "signatory_name")
    private String signatoryName;

    @Column(name = "signatory_role", length = 120)
    private String signatoryRole;

    private String email;

    @Column(length = 2)
    private String country;

    @Column(name = "tax_resident", nullable = false)
    private boolean taxResident = true;

    @Column(name = "logo_id")
    private UUID logoId;

    @Column(name = "accent_color", length = 7)
    private String accentColor;

    @Column(name = "footer_text", length = 500)
    private String footerText;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
