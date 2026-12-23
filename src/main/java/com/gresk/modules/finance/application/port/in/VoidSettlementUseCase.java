package com.gresk.modules.finance.application.port.in;

import java.util.UUID;

/** Anula una liquidación sin pagar y cancela su saldo. */
public interface VoidSettlementUseCase {

    void execute(UUID settlementId, UUID promoterId);
}
