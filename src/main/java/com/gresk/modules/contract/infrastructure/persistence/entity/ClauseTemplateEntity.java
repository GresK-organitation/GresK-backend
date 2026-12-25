package com.gresk.modules.contract.infrastructure.persistence.entity;

import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.model.valueobject.ClauseCategory;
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
@Table(name = "clause_templates")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ClauseTemplateEntity {

    @Id
    private UUID id;

    /** {@code null} en las de sistema. */
    @Column(name = "promoter_id", updatable = false)
    private UUID promoterId;

    @Column(name = "system_default", nullable = false, updatable = false)
    private boolean systemDefault;

    @Column(nullable = false, updatable = false, length = 60)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ClauseCategory category;

    @Column(nullable = false)
    private String title;

    @Column(name = "content_template", nullable = false, columnDefinition = "TEXT")
    private String contentTemplate;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "applicable_types", nullable = false, columnDefinition = "jsonb")
    private List<ContractType> applicableTypes;

    @Column(name = "jurisdiction_scope", length = 10)
    private String jurisdictionScope;

    /** Cuántas veces se ha redactado. No es el bloqueo optimista, que es {@code lockVersion}. */
    @Column(name = "version", nullable = false)
    private int revision;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(name = "lock_version", nullable = false)
    private Long lockVersion;

    /** Copia lo que puede cambiar. */
    public void update(ClauseTemplateEntity changed) {
        this.category = changed.category;
        this.title = changed.title;
        this.contentTemplate = changed.contentTemplate;
        this.applicableTypes = changed.applicableTypes;
        this.jurisdictionScope = changed.jurisdictionScope;
        this.revision = changed.revision;
        this.active = changed.active;
        this.updatedAt = changed.updatedAt;
    }
}
