package com.gresk.modules.supplier.infrastructure.persistence.entity;

import com.gresk.modules.supplier.api.SupplierCategory;
import com.gresk.modules.supplier.domain.model.valueobject.PricingUnit;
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

/** Un precio del catálogo. No cambia una vez guardado. */
@Entity
@Table(name = "supplier_catalog_items")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CatalogItemEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false, updatable = false)
    private SupplierEntity supplier;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private SupplierCategory category;

    @Column(name = "item_name", nullable = false) private String itemName;
    @Column(name = "unit_price_amount", precision = 12, scale = 2, nullable = false) private BigDecimal unitPriceAmount;
    @Column(name = "unit_price_currency", length = 3, nullable = false) private String unitPriceCurrency;

    @Enumerated(EnumType.STRING)
    @Column(name = "pricing_unit", length = 20, nullable = false)
    private PricingUnit pricingUnit;

    @Column(name = "lead_time_days") private Integer leadTimeDays;
    @Column(nullable = false) private boolean active;
    @Column(columnDefinition = "TEXT") private String notes;
    @Column(nullable = false) private int position;

    CatalogItemEntity adoptedBy(SupplierEntity owner) {
        supplier = owner;
        return this;
    }
}
