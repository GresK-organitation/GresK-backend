package com.gresk.modules.contract.domain.service;

import com.gresk.modules.contract.domain.model.AuditTrailEntry;
import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.valueobject.AuditAction;
import com.gresk.modules.contract.domain.port.out.AuditTrailRepository;

import java.util.Map;

/** Anota en el registro del contrato lo que hace la promotora. */
public class ContractHistory {

    private final AuditTrailRepository trail;

    public ContractHistory(AuditTrailRepository trail) {
        this.trail = trail;
    }

    public void record(Contract contract, AuditAction action) {
        record(contract, action, Map.of());
    }

    public void record(Contract contract, AuditAction action, Map<String, Object> metadata) {
        trail.append(AuditTrailEntry.now(contract.getId(), action, contract.getPromoterId().toString(), metadata));
    }
}
