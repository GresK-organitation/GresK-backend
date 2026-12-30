package com.gresk.modules.finance.infrastructure.persistence.mapper;

import com.gresk.modules.finance.domain.model.EventFinancialPlan;
import com.gresk.modules.finance.domain.model.EventFinancialPlanId;
import com.gresk.modules.finance.domain.model.valueobject.CostLine;
import com.gresk.modules.finance.domain.model.valueobject.CostLineId;
import com.gresk.modules.finance.infrastructure.persistence.entity.CostLineEntity;
import com.gresk.modules.finance.infrastructure.persistence.entity.EventFinancialPlanEntity;
import com.gresk.shared.domain.id.EventId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EventFinancialPlanEntityMapper {

    public EventFinancialPlan toDomain(EventFinancialPlanEntity entity) {
        return EventFinancialPlan.reconstitute(new EventFinancialPlanId(entity.getId()), PromoterId.of(entity.getPromoterId()),
                new EventId(entity.getEventId()), entity.getDeviationThresholdPercentage(),
                entity.getCostLines().stream().map(this::toDomain).toList(), entity.getCreatedAt(), entity.getUpdatedAt());
    }

    public EventFinancialPlanEntity toEntity(EventFinancialPlan plan) {
        EventFinancialPlanEntity entity = EventFinancialPlanEntity.builder()
                .id(plan.getId().value()).promoterId(plan.getPromoterId().value()).eventId(plan.getEventId().value())
                .deviationThresholdPercentage(plan.getDeviationThresholdPercentage()).createdAt(plan.getCreatedAt()).updatedAt(plan.getUpdatedAt())
                .build();
        List<CostLine> lines = plan.getCostLines();
        for (int position = 0; position < lines.size(); position++) {
            entity.getCostLines().add(toEntity(lines.get(position), position, entity));
        }
        return entity;
    }

    private CostLine toDomain(CostLineEntity entity) {
        return new CostLine(new CostLineId(entity.getId()), entity.getCategory(), entity.getSubcategory(), entity.getDescription(),
                Amounts.toMoney(entity.getBudgetedAmount(), entity.getCurrency()), entity.getVariablePercentage());
    }

    private CostLineEntity toEntity(CostLine line, int position, EventFinancialPlanEntity plan) {
        Money budgeted = line.budgetedAmount();
        return CostLineEntity.builder().id(line.id().value()).plan(plan).category(line.category()).subcategory(line.subcategory())
                .description(line.description()).budgetedAmount(Amounts.toAmount(budgeted)).currency(budgeted == null ? null : budgeted.currency())
                .variablePercentage(line.variablePercentage()).position(position).build();
    }
}
