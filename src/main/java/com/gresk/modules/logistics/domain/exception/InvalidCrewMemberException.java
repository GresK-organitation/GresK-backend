package com.gresk.modules.logistics.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class InvalidCrewMemberException extends BusinessRuleException {
    public InvalidCrewMemberException(String message) {
        super("INVALID_CREW_MEMBER", message);
    }
}
