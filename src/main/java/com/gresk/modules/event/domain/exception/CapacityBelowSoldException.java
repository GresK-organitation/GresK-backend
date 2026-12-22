package com.gresk.modules.event.domain.exception;

import com.gresk.shared.domain.exception.BusinessRuleException;

public class CapacityBelowSoldException extends BusinessRuleException {

    public CapacityBelowSoldException(int total, int sold) {
        super("CAPACITY_BELOW_SOLD", "El aforo no puede ser de " + total + ": ya hay " + sold + " entradas vendidas.");
    }
}
