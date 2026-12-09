package com.gresk.modules.contract.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "contract_logos")
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ContractLogoEntity {

    @Id
    @Column(columnDefinition = "UUID", nullable = false)
    private UUID id;

    @Column(name = "promoter_id", nullable = false)
    private UUID promoterId;

    @JdbcTypeCode(SqlTypes.VARBINARY)
    @Column(nullable = false)
    private byte[] content;

    @Column(name = "content_type", length = 20, nullable = false)
    private String contentType;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
