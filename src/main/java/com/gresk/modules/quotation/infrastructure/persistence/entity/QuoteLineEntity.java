package com.gresk.modules.quotation.infrastructure.persistence.entity;

import com.gresk.modules.quotation.domain.model.valueobject.RiderType;
import com.gresk.modules.rider.api.FulfillmentSource;
import com.gresk.modules.rider.api.RiderItemCategory;
import jakarta.persistence.Column;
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

import java.math.BigDecimal;
import java.util.UUID;

/** Una línea de la cotización. Solo cambia a través de ella, y lo único que cambia es quién la pone. */
@Entity
@Table(name = "quote_lines")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class QuoteLineEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quote_id", nullable = false, updatable = false)
    private EventQuoteEntity quote;

    @Enumerated(EnumType.STRING)
    @Column(name = "rider_type", length = 20, nullable = false)
    private RiderType riderType;

    @Column(name = "rider_id", nullable = false) private UUID riderId;
    @Column(name = "line_item_id", nullable = false) private UUID lineItemId;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private RiderItemCategory category;

    @Column(nullable = false) private String description;
    @Column(nullable = false) private int quantity;

    @Enumerated(EnumType.STRING)
    @Column(name = "fulfillment_source", length = 20, nullable = false)
    private FulfillmentSource fulfillmentSource;

    @Column(name = "supplier_id") private UUID supplierId;
    @Column(name = "catalog_item_id") private UUID catalogItemId;
    @Column(name = "unit_cost_amount", precision = 12, scale = 2) private BigDecimal unitCostAmount;
    @Column(name = "unit_cost_currency", length = 3) private String unitCostCurrency;
    @Column(nullable = false) private int position;

    void update(QuoteLineEntity changed) {
        supplierId = changed.supplierId;
        catalogItemId = changed.catalogItemId;
        unitCostAmount = changed.unitCostAmount;
        unitCostCurrency = changed.unitCostCurrency;
    }
}
