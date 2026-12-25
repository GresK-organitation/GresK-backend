package com.gresk.modules.finance.application.port.in;

import com.gresk.modules.finance.application.command.CreateSettlementAgreementCommand;
import com.gresk.modules.finance.domain.model.SettlementAgreement;

/** Pacta cómo se reparte la taquilla de un contrato firmado. */
public interface CreateSettlementAgreementUseCase {

    SettlementAgreement execute(CreateSettlementAgreementCommand command);
}
