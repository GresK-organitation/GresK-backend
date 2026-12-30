package com.gresk.modules.contract.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;
import java.util.UUID;

/** La producción a la que se intenta vincular un contrato no existe o no es de la promotora. */
public class ContractShowNotOwnedException extends BusinessRuleException {
    public ContractShowNotOwnedException(UUID showId) {
        super("CONTRACT_SHOW_NOT_OWNED", "La producción " + showId + " no existe o no es tuya, así que no se puede vincular al contrato");
    }
}
