package com.gresk.modules.quotation.infrastructure.persistence.entity;

import com.gresk.modules.quotation.domain.model.QuoteStatus;
import com.gresk.shared.infrastructure.persistence.ChildRows;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.UnaryOperator;

@Entity
@Table(name = "event_quotes")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class EventQuoteEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "event_id", nullable = false, updatable = false, unique = true) private UUID eventId;
    @Column(name = "promoter_id", nullable = false, updatable = false) private UUID promoterId;
    @Column(nullable = false, updatable = false, length = 3) private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private QuoteStatus status;

    @OneToMany(mappedBy = "quote", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position")
    @Builder.Default
    private List<QuoteLineEntity> lines = new ArrayList<>();

    @Version
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    /** Las líneas son siempre las mismas: se crean con la cotización. */
    public void update(EventQuoteEntity changed) {
        status = changed.status;
        updatedAt = changed.updatedAt;
        ChildRows.replace(lines, changed.lines, QuoteLineEntity::getId, QuoteLineEntity::update, UnaryOperator.identity());
    }
}
