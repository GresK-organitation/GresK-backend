package com.gresk.modules.contract.infrastructure.persistence.entity;

import com.gresk.modules.contract.domain.model.valueobject.CompanyBranding;
import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/** Los datos de empresa y la marca de una promotora. Se guardan por separado, así que cada parte cambia solo sus columnas. */
@Entity
@Table(name = "promoter_company_profiles")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CompanyProfileEntity {

    @Id
    @Column(name = "promoter_id")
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

    @Version
    @Column(nullable = false)
    private Long version;

    public CompanyProfileEntity(UUID promoterId) {
        this.promoterId = promoterId;
    }

    public void updateProfile(ContractParty profile) {
        this.name = profile.name();
        this.taxId = profile.taxId();
        this.address = profile.address();
        this.signatoryName = profile.signatoryName();
        this.signatoryRole = profile.signatoryRole();
        this.email = profile.email();
        this.country = profile.country();
        this.taxResident = profile.taxResident();
        this.updatedAt = Instant.now();
    }

    public void updateBranding(CompanyBranding branding) {
        this.logoId = branding.logoId();
        this.accentColor = branding.accentColor();
        this.footerText = branding.footerText();
        this.updatedAt = Instant.now();
    }
}
