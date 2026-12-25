package com.gresk.modules.contract.infrastructure.persistence.mapper;

import com.gresk.modules.contract.domain.model.BlueprintId;
import com.gresk.modules.contract.domain.model.ContractBlueprint;
import com.gresk.modules.contract.domain.model.valueobject.BlueprintContent;
import com.gresk.modules.contract.infrastructure.persistence.entity.ContractBlueprintEntity;
import com.gresk.shared.domain.id.PromoterId;
import org.springframework.stereotype.Component;

@Component
public class ContractBlueprintEntityMapper {

    public ContractBlueprint toDomain(ContractBlueprintEntity entity) {
        BlueprintContent content = new BlueprintContent(entity.getType(), entity.getName(), entity.getClauses(), entity.getPaymentTerms(),
                entity.getJurisdiction(), entity.getLayout());
        return ContractBlueprint.reconstitute(new BlueprintId(entity.getId()),
                entity.getPromoterId() == null ? null : PromoterId.of(entity.getPromoterId()), content, entity.getCreatedAt(),
                entity.getUpdatedAt());
    }

    public ContractBlueprintEntity toEntity(ContractBlueprint blueprint) {
        BlueprintContent content = blueprint.getContent();
        return ContractBlueprintEntity.builder()
                .id(blueprint.getId().value())
                .promoterId(blueprint.isSystem() ? null : blueprint.getPromoterId().value())
                .type(content.type())
                .name(content.name())
                .clauses(content.clauses())
                .paymentTerms(content.paymentTerms())
                .jurisdiction(content.jurisdiction())
                .layout(content.layout())
                .createdAt(blueprint.getCreatedAt())
                .updatedAt(blueprint.getUpdatedAt())
                .build();
    }
}
