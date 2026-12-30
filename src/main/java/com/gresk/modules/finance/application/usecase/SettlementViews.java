package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.event.api.EventApi;
import com.gresk.modules.event.api.EventView;
import com.gresk.modules.finance.application.dto.SettlementDetails;
import com.gresk.modules.finance.domain.model.PaymentInstallment;
import com.gresk.modules.finance.domain.model.Settlement;
import com.gresk.modules.finance.domain.model.SettlementAgreement;
import com.gresk.modules.finance.domain.model.SettlementAgreementId;
import com.gresk.modules.finance.domain.port.out.PaymentInstallmentRepository;
import com.gresk.modules.finance.domain.port.out.SettlementAgreementRepository;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/** Completa las liquidaciones con su acuerdo, su concierto y lo ya pagado al artista. */
@Component
@RequiredArgsConstructor
class SettlementViews {

    private final SettlementAgreementRepository agreements;
    private final PaymentInstallmentRepository installments;
    private final EventApi events;

    SettlementDetails of(Settlement settlement) {
        return of(List.of(settlement), settlement.getPromoterId()).getFirst();
    }

    /** En el mismo orden. */
    List<SettlementDetails> of(List<Settlement> settlements, PromoterId promoter) {
        if (settlements.isEmpty()) return List.of();
        Map<SettlementAgreementId, SettlementAgreement> byId = agreements.findAll(settlements.stream().map(Settlement::getAgreementId).toList());
        Map<UUID, EventView> onSale = events.findAll(settlements.stream().map(settlement -> settlement.getEventId().value()).collect(Collectors.toSet()));
        Map<ContractId, List<PaymentInstallment>> payments = installments.findByContracts(
                byId.values().stream().map(SettlementAgreement::getContractId).collect(Collectors.toSet()), promoter).stream()
                .collect(Collectors.groupingBy(PaymentInstallment::getContractId));
        return settlements.stream().map(settlement -> {
            SettlementAgreement agreement = byId.get(settlement.getAgreementId());
            Money paid = SettlementBalance.paid(payments.getOrDefault(agreement.getContractId(), List.of()), settlement.artistPayable().currency());
            return new SettlementDetails(settlement, agreement, onSale.get(settlement.getEventId().value()), paid);
        }).toList();
    }
}
