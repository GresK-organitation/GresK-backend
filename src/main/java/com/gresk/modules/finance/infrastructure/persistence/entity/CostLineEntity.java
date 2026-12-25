package com.gresk.modules.finance.infrastructure.persistence.entity;

import com.gresk.modules.finance.api.CostSubcategory;
import com.gresk.modules.finance.domain.model.valueobject.CostType;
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

/** Un coste previsto. Solo cambia a través de su presupuesto. */
@Entity
@Table(name = "cost_lines")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class CostLineEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plan_id", nullable = false, updatable = false)
    private EventFinancialPlanEntity plan;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CostType category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CostSubcategory subcategory;

    @Column(length = 500) private String description;
    @Column(name = "budgeted_amount", precision = 12, scale = 2) private BigDecimal budgetedAmount;
    @Column(length = 3) private String currency;
    @Column(name = "variable_percentage", precision = 5, scale = 2) private BigDecimal variablePercentage;
    @Column(nullable = false) private int position;

    void update(CostLineEntity changed) {
        category = changed.category;
        subcategory = changed.subcategory;
        description = changed.description;
        budgetedAmount = changed.budgetedAmount;
        currency = changed.currency;
        variablePercentage = changed.variablePercentage;
        position = changed.position;
    }

    CostLineEntity adoptedBy(EventFinancialPlanEntity owner) {
        plan = owner;
        return this;
    }
}
