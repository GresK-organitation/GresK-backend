package com.gresk.modules.finance.application.port.in;

import java.util.UUID;

/** Anula un acuerdo y su borrador de liquidación. No se puede si ya hay una aprobada. */
public interface VoidSettlementAgreementUseCase {

    void execute(UUID agreementId, UUID promoterId);
}
