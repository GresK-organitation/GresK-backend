package com.gresk.modules.contract.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

public class ContractVersionNotFoundException extends NotFoundException {
    public ContractVersionNotFoundException(String id) {
        super("CONTRACT_VERSION_NOT_FOUND", "Contract version not found: " + id);
    }
}
