package com.gresk.modules.contract.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;
import java.util.UUID;

/** El evento al que se intenta vincular un contrato no existe o no pertenece a la promotora. */
public class ContractEventNotOwnedException extends BusinessRuleException {
    public ContractEventNotOwnedException(UUID eventId) {
        super("CONTRACT_EVENT_NOT_OWNED", "El evento " + eventId + " no existe o no es tuyo, así que no se puede vincular al contrato");
    }
}
