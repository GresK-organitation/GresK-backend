package com.gresk.modules.contract.infrastructure.persistence.mapper;

import com.gresk.modules.contract.domain.model.AuditTrailEntry;
import com.gresk.modules.contract.infrastructure.persistence.entity.AuditTrailEntity;
import com.gresk.shared.domain.id.ContractId;
import org.springframework.stereotype.Component;

@Component
public class AuditTrailEntityMapper {

    public AuditTrailEntry toDomain(AuditTrailEntity entity) {
        return new AuditTrailEntry(entity.getId(), ContractId.of(entity.getContractId()), entity.getAction(), entity.getActor(),
                entity.getOccurredAt(), entity.getMetadata());
    }

    public AuditTrailEntity toEntity(AuditTrailEntry entry) {
        return new AuditTrailEntity(entry.id(), entry.contractId().value(), entry.action(), entry.actor(), entry.occurredAt(),
                entry.metadata().isEmpty() ? null : entry.metadata());
    }
}
