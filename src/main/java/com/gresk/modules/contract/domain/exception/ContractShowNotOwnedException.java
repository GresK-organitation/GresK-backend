package com.gresk.modules.contract.domain.exception;

import java.util.UUID;

/** La producción a la que se intenta vincular un contrato no existe o no es de la promotora. */
public class ContractShowNotOwnedException extends RuntimeException {
    public ContractShowNotOwnedException(UUID showId) {
        super("La producción " + showId + " no existe o no es tuya, así que no se puede vincular al contrato");
    }
}
