package com.gresk.modules.contract.infrastructure.persistence.entity;

import com.gresk.modules.contract.domain.model.ContractVersionStatus;
import com.gresk.modules.contract.domain.model.valueobject.ContractClause;
import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import com.gresk.modules.contract.domain.model.valueobject.FinancialTerms;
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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "contract_versions")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ContractVersionEntity {

    @Id
    private UUID id;

    @Column(name = "contract_id", nullable = false, updatable = false)
    private UUID contractId;

    @Column(name = "version_number", nullable = false, updatable = false)
    private int versionNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ContractVersionStatus status;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "party_a", updatable = false, columnDefinition = "jsonb")
    private ContractParty partyA;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "party_b", updatable = false, columnDefinition = "jsonb")
    private ContractParty partyB;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "performance_details", updatable = false, columnDefinition = "jsonb")
    private PerformanceJson performance;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "financial_terms", updatable = false, columnDefinition = "jsonb")
    private FinancialTerms financial;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, updatable = false, columnDefinition = "jsonb")
    private List<ContractClause> clauses;

    @Column(updatable = false)
    private String jurisdiction;

    @Column(name = "contract_city", updatable = false, length = 100)
    private String contractCity;

    @Column(name = "contract_date", updatable = false)
    private LocalDate contractDate;

    @Column(name = "change_summary", updatable = false, length = 1000)
    private String changeSummary;

    @Column(name = "created_by", updatable = false)
    private String createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Version
    @Column(nullable = false)
    private Long version;

    /** Lo único que cambia de una versión guardada es si sigue siendo la última. */
    public void update(ContractVersionEntity changed) {
        this.status = changed.status;
    }
}
