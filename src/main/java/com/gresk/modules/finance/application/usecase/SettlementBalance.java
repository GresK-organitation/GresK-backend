package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.finance.domain.model.InstallmentStatus;
import com.gresk.modules.finance.domain.model.PaymentInstallment;
import com.gresk.modules.finance.domain.model.Settlement;
import com.gresk.modules.finance.domain.model.SettlementAgreement;
import com.gresk.modules.finance.domain.model.SettlementStatus;
import com.gresk.modules.finance.domain.port.out.PaymentInstallmentRepository;
import com.gresk.modules.finance.domain.port.out.SettlementAgreementRepository;
import com.gresk.modules.finance.domain.port.out.SettlementRepository;
import com.gresk.shared.domain.valueobject.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Lo que queda por pagar al artista tras su liquidación. Va en la misma transacción que la aprobación: nunca queda una liquidación
 * aprobada sin su saldo, ni un saldo que ignore los anticipos.
 */
@Component
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
class SettlementBalance {

    private final SettlementRepository settlements;
    private final SettlementAgreementRepository agreements;
    private final PaymentInstallmentRepository installments;

    /** Guarda la liquidación recién aprobada y sustituye los plazos pendientes del contrato por uno solo con lo que falta. */
    Settlement scheduleRemaining(Settlement settlement, SettlementAgreement agreement) {
        List<PaymentInstallment> scheduled = installments.findByContract(agreement.getContractId());
        Money payable = settlement.artistPayable();
        Money paid = paid(scheduled, payable.currency());
        LocalDate dueDate = replacePending(scheduled, settlement);
        if (!payable.isGreaterThan(paid)) {
            settlement.markPaid();
            return settlements.save(settlement);
        }
        Settlement approved = settlements.save(settlement);
        installments.save(PaymentInstallment.scheduleBalance(settlement.getPromoterId(), agreement.getContractId(), settlement.getId(),
                payable.subtract(paid), dueDate, "Saldo de la liquidación"));
        return approved;
    }

    /** Al anular una liquidación, su saldo se cancela y vuelven los plazos que había antes de aprobarla. */
    void undo(Settlement settlement) {
        installments.findBySettlement(settlement.getId()).stream().filter(PaymentInstallment::isPending).forEach(installment -> {
            installment.cancel();
            installments.save(installment);
        });
        installments.findReplacedBy(settlement.getId()).forEach(installment -> {
            installment.restore();
            installments.save(installment);
        });
    }

    /** Con el último pago, la liquidación aprobada pasa a pagada. */
    void completeIfPaid(PaymentInstallment payment) {
        settlementOf(payment).filter(settlement -> settlement.getStatus() == SettlementStatus.APPROVED).ifPresent(settlement -> {
            SettlementAgreement agreement = agreements.findByIdAndPromoterId(settlement.getAgreementId(), settlement.getPromoterId()).orElseThrow();
            Money payable = settlement.artistPayable();
            Money paid = paid(installments.findByContract(agreement.getContractId()), payable.currency());
            if (payable.isGreaterThan(paid)) return;
            settlement.markPaid();
            settlements.save(settlement);
        });
    }

    /** Bloqueada: si se pagan dos plazos a la vez, el segundo ve el pago del primero. */
    private Optional<Settlement> settlementOf(PaymentInstallment payment) {
        if (payment.getSettlementId() != null) return settlements.lock(payment.getSettlementId());
        return agreements.findActiveByContract(payment.getContractId()).flatMap(agreement -> settlements.findCurrent(agreement.getId()))
                .flatMap(settlement -> settlements.lock(settlement.getId()));
    }

    /** @return el vencimiento más tardío de los cancelados, o hoy si no hay ninguno posterior */
    private LocalDate replacePending(List<PaymentInstallment> scheduled, Settlement settlement) {
        LocalDate latest = FinanceCalendar.today();
        for (PaymentInstallment installment : scheduled) {
            if (!installment.isPending()) continue;
            if (installment.getDueDate().isAfter(latest)) latest = installment.getDueDate();
            installment.replaceWith(settlement.getId());
            installments.save(installment);
        }
        return latest;
    }

    static Money paid(List<PaymentInstallment> scheduled, String currency) {
        return scheduled.stream().filter(installment -> installment.getStatus() == InstallmentStatus.PAID).map(PaymentInstallment::getAmount)
                .reduce(Money.zero(currency), Money::add);
    }
}
