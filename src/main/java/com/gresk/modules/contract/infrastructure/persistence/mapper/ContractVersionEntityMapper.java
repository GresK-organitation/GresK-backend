package com.gresk.modules.contract.infrastructure.persistence.mapper;

import com.gresk.modules.contract.domain.model.ContractVersion;
import com.gresk.modules.contract.domain.model.ContractVersionId;
import com.gresk.modules.contract.domain.model.valueobject.ContractTerms;
import com.gresk.modules.contract.domain.model.valueobject.PerformanceDetails;
import com.gresk.modules.contract.infrastructure.persistence.entity.ContractVersionEntity;
import com.gresk.modules.contract.infrastructure.persistence.entity.PerformanceJson;
import com.gresk.shared.domain.id.ContractId;
import org.springframework.stereotype.Component;

@Component
public class ContractVersionEntityMapper {

    public ContractVersion toDomain(ContractVersionEntity entity) {
        PerformanceJson performance = entity.getPerformance();
        ContractTerms terms = new ContractTerms(entity.getPartyA(), entity.getPartyB(),
                performance == null ? null : new PerformanceDetails(performance.venue(), performance.eventDate(),
                        performance.durationMinutes(), performance.showTime()),
                entity.getFinancial(), entity.getClauses(), entity.getJurisdiction(), entity.getContractCity(), entity.getContractDate());
        return ContractVersion.reconstitute(new ContractVersionId(entity.getId()), ContractId.of(entity.getContractId()),
                entity.getVersionNumber(), terms, entity.getChangeSummary(), entity.getCreatedBy(), entity.getCreatedAt(), entity.getStatus());
    }

    public ContractVersionEntity toEntity(ContractVersion version) {
        ContractTerms terms = version.getTerms();
        PerformanceDetails performance = terms.performance();
        return ContractVersionEntity.builder()
                .id(version.getId().value())
                .contractId(version.getContractId().value())
                .versionNumber(version.getVersionNumber())
                .status(version.getStatus())
                .partyA(terms.partyA())
                .partyB(terms.partyB())
                .performance(performance == null ? null : new PerformanceJson(performance.venue(), performance.eventDate(),
                        performance.durationMinutes(), performance.showTime()))
                .financial(terms.financial())
                .clauses(terms.clauses())
                .jurisdiction(terms.jurisdiction())
                .contractCity(terms.city())
                .contractDate(terms.date())
                .changeSummary(version.getChangeSummary())
                .createdBy(version.getCreatedBy())
                .createdAt(version.getCreatedAt())
                .build();
    }
}
