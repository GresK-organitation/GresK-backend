package com.gresk.modules.contract.infrastructure.persistence.entity;

import com.gresk.modules.contract.domain.model.ContractType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "contract_blueprints")
@Getter
@Setter
@NoArgsConstructor
public class ContractBlueprintEntity {

    @Id
    @Column(columnDefinition = "UUID", nullable = false)
    private UUID id;

    @Column(name = "promoter_id")
    private UUID promoterId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ContractType type;

    @Column(nullable = false, length = 160)
    private String name;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    private String clauses;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payment_terms", columnDefinition = "jsonb", nullable = false)
    private String paymentTerms;

    @Column(length = 160)
    private String jurisdiction;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private String layout;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
