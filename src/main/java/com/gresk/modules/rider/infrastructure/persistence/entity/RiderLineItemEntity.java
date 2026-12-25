package com.gresk.modules.rider.infrastructure.persistence.entity;

import com.gresk.modules.rider.api.FulfillmentSource;
import com.gresk.modules.rider.api.RiderItemCategory;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "technical_rider_line_items")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class RiderLineItemEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rider_id", updatable = false, nullable = false)
    private RiderEntity rider;

    @Column(nullable = false) private int position;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RiderItemCategory category;

    @Column(nullable = false) private String description;
    @Column(nullable = false) private int quantity;
    @Column(nullable = false) private boolean required;

    /** {@code null} si no tiene. */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, String> attributes;

    @Enumerated(EnumType.STRING)
    @Column(name = "fulfillment_source", nullable = false, length = 20)
    private FulfillmentSource fulfillmentSource;

    /** {@code null} si no se ha propuesto ninguna alternativa. */
    @Embedded
    private EquivalenceEmbeddable equivalence;

    @Column(columnDefinition = "TEXT") private String notes;

    void update(RiderLineItemEntity changed) {
        position = changed.position;
        category = changed.category;
        description = changed.description;
        quantity = changed.quantity;
        required = changed.required;
        attributes = changed.attributes;
        fulfillmentSource = changed.fulfillmentSource;
        equivalence = changed.equivalence;
        notes = changed.notes;
    }

    RiderLineItemEntity in(RiderEntity parent) {
        rider = parent;
        return this;
    }
}
