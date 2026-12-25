package com.gresk.modules.contract.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class ContractLinkNotOwnedException extends BusinessRuleException {
    public ContractLinkNotOwnedException(String what) {
        super("CONTRACT_LINK_NOT_OWNED", "El " + what + " indicado no existe o no pertenece a tu promotora", what);
    }
}
