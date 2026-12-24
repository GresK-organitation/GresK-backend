package com.gresk.modules.contract.domain.exception;

import com.gresk.shared.domain.exception.ValidationException;

/** Un dato del contrato no puede ser ese. El mensaje es para el usuario. */
public class InvalidContractDataException extends ValidationException {

    public InvalidContractDataException(String message) {
        super("INVALID_CONTRACT_DATA", message);
    }
}
