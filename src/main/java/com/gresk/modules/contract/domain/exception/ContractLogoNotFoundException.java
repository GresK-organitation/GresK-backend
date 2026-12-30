package com.gresk.modules.contract.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

public class ContractLogoNotFoundException extends NotFoundException {

    public ContractLogoNotFoundException(UUID logoId) {
        super("CONTRACT_LOGO_NOT_FOUND", "Logo not found: " + logoId);
    }
}
