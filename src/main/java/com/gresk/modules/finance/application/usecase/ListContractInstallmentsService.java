package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.finance.application.port.in.ListContractInstallmentsUseCase;
import com.gresk.modules.finance.domain.model.PaymentInstallment;
import com.gresk.modules.finance.domain.port.out.PaymentInstallmentRepository;
import com.gresk.shared.domain.PageQuery;
import com.gresk.shared.domain.PageResult;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.shared.domain.id.PromoterId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ListContractInstallmentsService implements ListContractInstallmentsUseCase {

    private final PaymentInstallmentRepository installments;

    @Override
    public PageResult<PaymentInstallment> execute(UUID contractId, UUID promoterId, PageQuery page) {
        return installments.findByContract(ContractId.of(contractId), PromoterId.of(promoterId), page);
    }
}
