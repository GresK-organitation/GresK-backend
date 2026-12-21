package com.gresk.modules.finance.application.usecase;

import com.gresk.modules.finance.domain.model.*;
import com.gresk.modules.finance.domain.port.out.PaymentInstallmentRepositoryPort;
import com.gresk.modules.finance.domain.port.out.SettlementAgreementRepositoryPort;
import com.gresk.modules.finance.domain.port.out.SettlementRepositoryPort;
import com.gresk.shared.domain.valueobject.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

/**
 * Lo que queda por pagar al artista tras su liquidación. Va en la misma transacción que la aprobación:
 * nunca queda una liquidación aprobada sin su saldo, ni un saldo que ignore los anticipos.
 */
@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.MANDATORY)
class SettlementBalanceService {

    private final SettlementRepositoryPort          settlements;
    private final SettlementAgreementRepositoryPort agreements;
    private final PaymentInstallmentRepositoryPort  installments;

    /** Saldo = lo que le corresponde − lo ya pagado. Sustituye a los plazos del contrato aún pendientes. */
    Settlement scheduleRemaining(Settlement settlement) {
        UUID contractId = contractOf(settlement);
        LocalDate dueDate = LocalDate.now();
        for (PaymentInstallment i : installmentsOf(settlement, contractId)) {
            if (i.getStatus() != InstallmentStatus.PENDING) continue;
            if (i.getDueDate().isAfter(dueDate)) dueDate = i.getDueDate();
            i.cancel();
            installments.save(i);
        }

        Money payable = settlement.getArtistPayableAmount();
        Money paid = paid(settlement, contractId);
        if (!payable.isGreaterThan(paid)) {
            settlement.markPaid();
            return settlements.save(settlement);
        }
        installments.save(PaymentInstallment.scheduleBalance(settlement.getPromoterId(), contractId,
                settlement.getId().value(), payable.subtract(paid), dueDate, "Saldo de la liquidación"));
        return settlement;
    }

    void cancelPending(Settlement settlement) {
        for (PaymentInstallment i : installments.findByLinkedSettlementId(settlement.getId().value())) {
            if (i.getStatus() != InstallmentStatus.PENDING) continue;
            i.cancel();
            installments.save(i);
        }
    }

    /** Con el último pago, la liquidación aprobada pasa a pagada. */
    void completeIfPaid(PaymentInstallment payment) {
        approvedSettlementFor(payment).ifPresent(settlement -> {
            if (settlement.getArtistPayableAmount().isGreaterThan(paid(settlement, contractOf(settlement)))) return;
            settlement.markPaid();
            settlements.save(settlement);
        });
    }

    private Optional<Settlement> approvedSettlementFor(PaymentInstallment payment) {
        Optional<Settlement> linked = payment.getLinkedSettlementId() == null ? Optional.empty()
                : settlements.findById(SettlementId.of(payment.getLinkedSettlementId().toString()));
        if (linked.isEmpty() && payment.getLinkedContractId() != null) {
            linked = agreements.findActiveByLinkedContractId(payment.getLinkedContractId())
                    .flatMap(a -> settlements.findBySettlementAgreementId(a.getId()).stream()
                            .filter(s -> s.getStatus() == SettlementStatus.APPROVED).findFirst());
        }
        return linked.filter(s -> s.getStatus() == SettlementStatus.APPROVED);
    }

    private Money paid(Settlement settlement, UUID contractId) {
        return installmentsOf(settlement, contractId).stream()
                .filter(i -> i.getStatus() == InstallmentStatus.PAID)
                .map(PaymentInstallment::getAmount)
                .reduce(Money.zero(settlement.getArtistPayableAmount().currency()), Money::add);
    }

    /** Los del contrato y los de la liquidación (los saldos antiguos solo estaban en la liquidación), sin repetir. */
    private Collection<PaymentInstallment> installmentsOf(Settlement settlement, UUID contractId) {
        Map<UUID, PaymentInstallment> all = new LinkedHashMap<>();
        if (contractId != null) installments.findByLinkedContractId(contractId).forEach(i -> all.put(i.getId().value(), i));
        installments.findByLinkedSettlementId(settlement.getId().value()).forEach(i -> all.put(i.getId().value(), i));
        return all.values();
    }

    private UUID contractOf(Settlement settlement) {
        return agreements.findById(settlement.getSettlementAgreementId())
                .map(SettlementAgreement::getLinkedContractId).orElse(null);
    }
}
