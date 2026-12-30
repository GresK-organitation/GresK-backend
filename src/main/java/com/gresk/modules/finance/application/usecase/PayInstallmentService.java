package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.finance.application.command.PayInstallmentCommand;
import com.gresk.modules.finance.application.port.in.PayInstallmentUseCase;
import com.gresk.modules.finance.domain.exception.InvalidInstallmentException;
import com.gresk.modules.finance.domain.model.PaymentInstallment;
import com.gresk.modules.finance.domain.model.valueobject.Withholding;
import com.gresk.modules.finance.domain.port.out.PaymentInstallmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class PayInstallmentService implements PayInstallmentUseCase {

    private final FinanceLookup lookup;
    private final PaymentInstallmentRepository installments;
    private final SettlementBalance balance;

    @Override
    public PaymentInstallment execute(PayInstallmentCommand command) {
        if (command.paidDate().isAfter(FinanceCalendar.today())) throw new InvalidInstallmentException("La fecha de pago no puede ser futura.");
        PaymentInstallment installment = lookup.installment(command.installmentId(), command.promoterId());
        installment.markPaid(command.paidDate(), command.paymentMethod(),
                Withholding.of(installment.getAmount(), command.withholdingKind(), command.withholdingRate(), command.exemptionReason()));
        PaymentInstallment paid = installments.save(installment);
        balance.completeIfPaid(paid);
        return paid;
    }
}
