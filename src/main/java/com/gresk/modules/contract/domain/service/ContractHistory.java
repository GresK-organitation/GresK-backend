package com.gresk.modules.contract.domain.service;

import com.gresk.modules.contract.domain.model.AuditTrailEntry;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.valueobject.AuditAction;
import com.gresk.modules.contract.domain.port.out.AuditTrailRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;

/** Anota en el registro del contrato lo que la promotora hace a mano. */
@Component
@RequiredArgsConstructor
public class ContractHistory {

    private final AuditTrailRepositoryPort auditTrailRepository;

    public void record(Contract contract, AuditAction action, String actor) {
        auditTrailRepository.append(AuditTrailEntry.record(contract.getId(), action, actor, null, null, Map.of(), null));
    }
}
