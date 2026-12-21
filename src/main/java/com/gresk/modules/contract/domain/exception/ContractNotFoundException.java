package com.gresk.modules.contract.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class ContractNotFoundException extends NotFoundException {
    public ContractNotFoundException(String id) {
        super("CONTRACT_NOT_FOUND", "Contract not found: " + id);
    }
}
