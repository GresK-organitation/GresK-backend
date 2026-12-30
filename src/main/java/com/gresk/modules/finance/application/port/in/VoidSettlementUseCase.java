package com.gresk.modules.finance.application.port.in;

import java.util.UUID;

/** Anula una liquidación sin pagar y cancela su saldo. Los plazos que había antes de aprobarla vuelven a estar pendientes. */
public interface VoidSettlementUseCase {

    void execute(UUID settlementId, UUID promoterId);
}
