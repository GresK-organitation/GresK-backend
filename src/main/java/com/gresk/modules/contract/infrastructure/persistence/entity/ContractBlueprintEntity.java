package com.gresk.modules.contract.infrastructure.persistence.entity;

import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.model.valueobject.BlueprintClause;
import com.gresk.modules.contract.domain.model.valueobject.ContractLayout;
import com.gresk.modules.contract.domain.model.valueobject.PaymentTerm;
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
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "contract_blueprints")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ContractBlueprintEntity {

    @Id
    private UUID id;

    /** {@code null} en las de sistema. */
    @Column(name = "promoter_id", updatable = false)
    private UUID promoterId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ContractType type;

    @Column(nullable = false, length = 160)
    private String name;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, columnDefinition = "jsonb")
    private List<BlueprintClause> clauses;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payment_terms", nullable = false, columnDefinition = "jsonb")
    private List<PaymentTerm> paymentTerms;

    @Column(length = 160)
    private String jurisdiction;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private ContractLayout layout;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(nullable = false)
    private Long version;

    /** Copia lo que puede cambiar. */
    public void update(ContractBlueprintEntity changed) {
        this.type = changed.type;
        this.name = changed.name;
        this.clauses = changed.clauses;
        this.paymentTerms = changed.paymentTerms;
        this.jurisdiction = changed.jurisdiction;
        this.layout = changed.layout;
        this.updatedAt = changed.updatedAt;
    }
}
