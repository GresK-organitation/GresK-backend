package com.gresk.modules.contract.domain.exception;

import com.gresk.shared.domain.exception.ForbiddenException;

public class ContractNotOwnedException extends ForbiddenException {
    public ContractNotOwnedException() {
        super("CONTRACT_NOT_OWNED", "You do not have permission to access this contract");
    }
}
