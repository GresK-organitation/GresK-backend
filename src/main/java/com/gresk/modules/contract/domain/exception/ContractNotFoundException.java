package com.gresk.modules.contract.domain.exception;

import com.gresk.shared.domain.exception.NotFoundException;

import java.util.UUID;

public class ContractNotFoundException extends NotFoundException {

    public ContractNotFoundException(UUID id) {
        super("CONTRACT_NOT_FOUND", "Contract not found: " + id);
    }

    private ContractNotFoundException() {
        super("CONTRACT_NOT_FOUND", "No contract is shared with this link");
    }

    /** El enlace público no lleva a ninguno: no existe, ha caducado o el contrato no se puede enseñar. */
    public static ContractNotFoundException forLink() {
        return new ContractNotFoundException();
    }
}
