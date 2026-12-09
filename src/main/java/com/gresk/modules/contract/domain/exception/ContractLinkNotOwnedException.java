package com.gresk.modules.contract.domain.exception;

public class ContractLinkNotOwnedException extends RuntimeException {
    public ContractLinkNotOwnedException(String what) {
        super("El " + what + " indicado no existe o no pertenece a tu promotora");
    }
}
