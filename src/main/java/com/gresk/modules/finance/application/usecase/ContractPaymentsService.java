package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.finance.api.ContractPaymentsApi;
import com.gresk.modules.finance.api.ContractPaymentsView;
import com.gresk.modules.finance.domain.model.InstallmentStatus;
import com.gresk.modules.finance.domain.model.PaymentInstallment;
import com.gresk.modules.finance.domain.model.Settlement;
import com.gresk.modules.finance.domain.model.valueobject.SettlementBreakdown;
import com.gresk.modules.finance.domain.port.out.PaymentInstallmentRepository;
import com.gresk.modules.finance.domain.port.out.SettlementRepository;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class ContractPaymentsService implements ContractPaymentsApi {

    private final PaymentInstallmentRepository installments;
    private final SettlementRepository settlements;

    @Override
    public Map<UUID, ContractPaymentsView> findByContracts(Collection<UUID> contractIds, UUID promoterId) {
        if (contractIds.isEmpty()) return Map.of();
        List<ContractId> ids = contractIds.stream().distinct().map(ContractId::of).toList();
        PromoterId promoter = PromoterId.of(promoterId);
        Map<ContractId, Settlement> current = settlements.findCurrentByContracts(ids, promoter);
        Map<ContractId, List<PaymentInstallment>> plans = installments.findByContracts(ids, promoter).stream()
                .filter(installment -> installment.getStatus() != InstallmentStatus.CANCELLED)
                .collect(Collectors.groupingBy(PaymentInstallment::getContractId));
        return ids.stream().collect(Collectors.toMap(ContractId::value, id -> toView(current.get(id), plans.getOrDefault(id, List.of()))));
    }

    private static ContractPaymentsView toView(Settlement settlement, List<PaymentInstallment> plan) {
        if (settlement == null && plan.isEmpty()) return ContractPaymentsView.NONE;
        return new ContractPaymentsView(settlement == null ? null : toView(settlement), plan.stream().map(ContractPaymentsService::toView).toList());
    }

    private static ContractPaymentsView.Settlement toView(Settlement settlement) {
        SettlementBreakdown breakdown = settlement.getBreakdown();
        return new ContractPaymentsView.Settlement(settlement.getId().value(), settlement.getStatus().name(), breakdown.dealType().name(),
                breakdown.netBoxOffice().amount(), amount(breakdown.guaranteedComponent()), amount(breakdown.percentageComponent()),
                breakdown.artistPayable().amount());
    }

    private static ContractPaymentsView.Installment toView(PaymentInstallment installment) {
        return new ContractPaymentsView.Installment(installment.getId().value(), installment.getPurpose().name(), installment.getDescription(),
                installment.getAmount().amount(), installment.getDueDate(), installment.getStatus().name(), installment.getPaidDate(),
                installment.getWithholding() == null ? null : amount(installment.getWithholding().withheldAmount()));
    }

    private static BigDecimal amount(Money money) {
        return money == null ? null : money.amount();
    }
}
