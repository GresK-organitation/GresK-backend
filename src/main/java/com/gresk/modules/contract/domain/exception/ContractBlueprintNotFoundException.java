package com.gresk.modules.contract.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

public class ContractBlueprintNotFoundException extends NotFoundException {

    public ContractBlueprintNotFoundException(UUID id) {
        super("CONTRACT_BLUEPRINT_NOT_FOUND", "Contract blueprint not found: " + id);
    }
}
