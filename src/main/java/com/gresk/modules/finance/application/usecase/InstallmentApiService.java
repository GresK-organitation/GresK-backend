package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.finance.api.InstallmentApi;
import com.gresk.modules.finance.api.InstallmentView;
import com.gresk.modules.finance.domain.model.PaymentInstallment;
import com.gresk.modules.finance.domain.port.out.PaymentInstallmentRepository;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class InstallmentApiService implements InstallmentApi {

    private final PaymentInstallmentRepository installments;

    @Override
    public List<InstallmentView> findByContracts(Collection<UUID> contractIds, UUID promoterId) {
        if (contractIds.isEmpty()) return List.of();
        return installments.findByContracts(contractIds.stream().map(ContractId::of).toList(), PromoterId.of(promoterId)).stream()
                .map(InstallmentApiService::toView).toList();
    }

    private static InstallmentView toView(PaymentInstallment installment) {
        return new InstallmentView(installment.getId().value(), installment.getContractId().value(), installment.getPurpose().name(),
                installment.getAmount().amount(), installment.getAmount().currency(), installment.getDueDate(), installment.getStatus().name());
    }
}
