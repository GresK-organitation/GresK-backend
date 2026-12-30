package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.finance.application.command.CorrectSettlementCommand;
import com.gresk.modules.finance.application.dto.SettlementDetails;
import com.gresk.modules.finance.application.port.in.CalculateSettlementUseCase;
import com.gresk.modules.finance.application.port.in.CorrectSettlementUseCase;
import com.gresk.modules.finance.application.port.in.CreateSettlementAgreementUseCase;
import com.gresk.modules.finance.application.port.in.VoidSettlementAgreementUseCase;
import com.gresk.modules.finance.application.port.in.VoidSettlementUseCase;
import com.gresk.modules.finance.domain.model.Settlement;
import com.gresk.modules.finance.domain.model.SettlementAgreement;
import com.gresk.modules.finance.domain.model.SettlementStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CorrectSettlementService implements CorrectSettlementUseCase {

    private final FinanceLookup lookup;
    private final VoidSettlementUseCase voidSettlement;
    private final VoidSettlementAgreementUseCase voidAgreement;
    private final CreateSettlementAgreementUseCase createAgreement;
    private final CalculateSettlementUseCase calculateSettlement;

    @Override
    public SettlementDetails execute(CorrectSettlementCommand command) {
        UUID promoterId = command.promoterId();
        Settlement wrong = lookup.settlement(command.settlementId(), promoterId);
        SettlementAgreement agreement = lookup.agreement(wrong.getAgreementId().value(), promoterId);
        if (wrong.getStatus() != SettlementStatus.VOIDED) voidSettlement.execute(command.settlementId(), promoterId);
        voidAgreement.execute(agreement.getId().value(), promoterId);
        SettlementAgreement corrected = createAgreement.execute(command.agreement(agreement.getContractId().value()));
        return calculateSettlement.execute(corrected.getId().value(), promoterId, command.ticketingCommission());
    }
}
