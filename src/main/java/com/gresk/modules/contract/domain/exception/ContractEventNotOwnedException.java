package com.gresk.modules.contract.domain.exception;

import java.util.UUID;

/** El evento al que se intenta vincular un contrato no existe o no pertenece a la promotora. */
public class ContractEventNotOwnedException extends RuntimeException {
    public ContractEventNotOwnedException(UUID eventId) {
        super("El evento " + eventId + " no existe o no es tuyo, así que no se puede vincular al contrato");
    }
}
