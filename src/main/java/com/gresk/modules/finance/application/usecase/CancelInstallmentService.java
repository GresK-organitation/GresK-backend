package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.finance.application.port.in.CancelInstallmentUseCase;
import com.gresk.modules.finance.domain.model.PaymentInstallment;
import com.gresk.modules.finance.domain.port.out.PaymentInstallmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CancelInstallmentService implements CancelInstallmentUseCase {

    private final FinanceLookup lookup;
    private final PaymentInstallmentRepository installments;

    @Override
    public void execute(UUID installmentId, UUID promoterId) {
        PaymentInstallment installment = lookup.installment(installmentId, promoterId);
        installment.cancel();
        installments.save(installment);
    }
}
