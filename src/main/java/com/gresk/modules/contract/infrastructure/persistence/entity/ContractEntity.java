package com.gresk.modules.contract.infrastructure.persistence.entity;

import com.gresk.modules.contract.domain.model.ContractStatus;
import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.model.valueobject.ContractClause;
import com.gresk.modules.contract.domain.model.valueobject.ContractLayout;
import com.gresk.shared.domain.LinkStatus;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "contracts")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ContractEntity {

    @Id
    private UUID id;

    @Column(name = "promoter_id", nullable = false, updatable = false)
    private UUID promoterId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false, length = 20)
    private ContractType type;

    @Column(name = "reference_number", nullable = false, updatable = false, length = 20)
    private String referenceNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ContractStatus status;

    @Embedded
    @AttributeOverride(name = "name", column = @Column(name = "party_a_name"))
    @AttributeOverride(name = "taxId", column = @Column(name = "party_a_tax_id", length = 50))
    @AttributeOverride(name = "address", column = @Column(name = "party_a_address", length = 500))
    @AttributeOverride(name = "signatoryName", column = @Column(name = "party_a_signatory_name"))
    @AttributeOverride(name = "signatoryRole", column = @Column(name = "party_a_signatory_role", length = 100))
    @AttributeOverride(name = "email", column = @Column(name = "party_a_email"))
    @AttributeOverride(name = "country", column = @Column(name = "party_a_country", length = 2))
    @AttributeOverride(name = "taxResident", column = @Column(name = "party_a_tax_resident", nullable = false))
    private PartyEmbeddable partyA;

    @Embedded
    @AttributeOverride(name = "name", column = @Column(name = "party_b_name"))
    @AttributeOverride(name = "taxId", column = @Column(name = "party_b_tax_id", length = 50))
    @AttributeOverride(name = "address", column = @Column(name = "party_b_address", length = 500))
    @AttributeOverride(name = "signatoryName", column = @Column(name = "party_b_signatory_name"))
    @AttributeOverride(name = "signatoryRole", column = @Column(name = "party_b_signatory_role", length = 100))
    @AttributeOverride(name = "email", column = @Column(name = "party_b_email"))
    @AttributeOverride(name = "country", column = @Column(name = "party_b_country", length = 2))
    @AttributeOverride(name = "taxResident", column = @Column(name = "party_b_tax_resident", nullable = false))
    private PartyEmbeddable partyB;

    @Embedded
    private PerformanceEmbeddable performance;

    @Embedded
    private FinancialEmbeddable financial;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private List<ContractClause> clauses;

    private String jurisdiction;

    @Column(name = "contract_city", length = 100)
    private String contractCity;

    @Column(name = "contract_date")
    private LocalDate contractDate;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private ContractLayout layout;

    @Column(name = "show_id")
    private UUID showId;

    @Column(name = "linked_event_id")
    private UUID linkedEventId;

    @Enumerated(EnumType.STRING)
    @Column(name = "link_status", nullable = false, length = 12)
    private LinkStatus linkStatus;

    @Column(name = "linked_artist_id")
    private UUID linkedArtistId;

    @Column(name = "linked_rider_id")
    private UUID linkedRiderId;

    @Column(name = "signed_pdf_asset_id", length = 512)
    private String signedPdfKey;

    @Column(name = "share_token", length = 36, unique = true)
    private String shareToken;

    @Column(name = "current_version_number", nullable = false)
    private int currentVersionNumber;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(nullable = false)
    private Long version;

    /** Copia lo que puede cambiar. */
    public void update(ContractEntity changed) {
        this.status = changed.status;
        this.partyA = changed.partyA;
        this.partyB = changed.partyB;
        this.performance = changed.performance;
        this.financial = changed.financial;
        this.clauses = changed.clauses;
        this.jurisdiction = changed.jurisdiction;
        this.contractCity = changed.contractCity;
        this.contractDate = changed.contractDate;
        this.layout = changed.layout;
        this.showId = changed.showId;
        this.linkedEventId = changed.linkedEventId;
        this.linkStatus = changed.linkStatus;
        this.linkedArtistId = changed.linkedArtistId;
        this.linkedRiderId = changed.linkedRiderId;
        this.signedPdfKey = changed.signedPdfKey;
        this.shareToken = changed.shareToken;
        this.currentVersionNumber = changed.currentVersionNumber;
        this.updatedAt = changed.updatedAt;
    }
}
