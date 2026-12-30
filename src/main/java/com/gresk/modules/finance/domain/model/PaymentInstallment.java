package com.gresk.modules.finance.domain.model;

import com.gresk.modules.finance.domain.exception.InvalidInstallmentException;
import com.gresk.modules.finance.domain.exception.InvalidInstallmentStatusTransitionException;
import com.gresk.modules.finance.domain.model.valueobject.Withholding;
import com.gresk.shared.domain.id.ContractId;
import com.gresk.shared.domain.id.PromoterId;
import com.gresk.shared.domain.valueobject.Money;
import lombok.Getter;

import java.time.LocalDate;

/** Un pago a un artista, previsto o ya hecho: un anticipo o el saldo de su liquidación. */
@Getter
public final class PaymentInstallment {

    private final PaymentInstallmentId id;
    private final PromoterId promoterId;
    private final InstallmentPurpose purpose;
    private final ContractId contractId;
    /** {@code null} si no sale de una liquidación. */
    private final SettlementId settlementId;
    /** Antes de retenciones. */
    private final Money amount;
    private final String description;
    private final LocalDate dueDate;
    private InstallmentStatus status;
    /** La liquidación que lo canceló al aprobarse, por si se anula; {@code null} si no fue así. */
    private SettlementId replacedBy;
    private LocalDate paidDate;
    private String paymentMethod;
    /** {@code null} hasta que se paga. */
    private Withholding withholding;

    private PaymentInstallment(PaymentInstallmentId id, PromoterId promoterId, InstallmentPurpose purpose, ContractId contractId, SettlementId settlementId,
                               Money amount, String description, LocalDate dueDate, InstallmentStatus status, SettlementId replacedBy, LocalDate paidDate,
                               String paymentMethod, Withholding withholding) {
        this.id = id;
        this.promoterId = promoterId;
        this.purpose = purpose;
        this.contractId = contractId;
        this.settlementId = settlementId;
        this.amount = amount;
        this.description = description;
        this.dueDate = dueDate;
        this.status = status;
        this.replacedBy = replacedBy;
        this.paidDate = paidDate;
        this.paymentMethod = paymentMethod;
        this.withholding = withholding;
    }

    public static PaymentInstallment scheduleDeposit(PromoterId promoterId, ContractId contractId, Money amount, LocalDate dueDate, String description) {
        return schedule(promoterId, InstallmentPurpose.DEPOSIT, contractId, null, amount, dueDate, description);
    }

    /** @param settlementId {@code null} si el contrato aún no se ha liquidado */
    public static PaymentInstallment scheduleBalance(PromoterId promoterId, ContractId contractId, SettlementId settlementId, Money amount,
                                                     LocalDate dueDate, String description) {
        return schedule(promoterId, InstallmentPurpose.BALANCE, contractId, settlementId, amount, dueDate, description);
    }

    private static PaymentInstallment schedule(PromoterId promoterId, InstallmentPurpose purpose, ContractId contractId, SettlementId settlementId,
                                               Money amount, LocalDate dueDate, String description) {
        if (amount.isZero()) throw new InvalidInstallmentException("El importe del plazo tiene que ser mayor que cero.");
        return new PaymentInstallment(PaymentInstallmentId.generate(), promoterId, purpose, contractId, settlementId, amount, description, dueDate,
                InstallmentStatus.PENDING, null, null, null, null);
    }

    public static PaymentInstallment reconstitute(PaymentInstallmentId id, PromoterId promoterId, InstallmentPurpose purpose, ContractId contractId,
                                                  SettlementId settlementId, Money amount, String description, LocalDate dueDate, InstallmentStatus status,
                                                  SettlementId replacedBy, LocalDate paidDate, String paymentMethod, Withholding withholding) {
        return new PaymentInstallment(id, promoterId, purpose, contractId, settlementId, amount, description, dueDate, status, replacedBy, paidDate, paymentMethod,
                withholding);
    }

    /** @param withholding calculada sobre el importe de este plazo */
    public void markPaid(LocalDate date, String method, Withholding withholding) {
        requirePending();
        status = InstallmentStatus.PAID;
        paidDate = date;
        paymentMethod = method;
        this.withholding = withholding;
    }

    public void cancel() {
        requirePending();
        status = InstallmentStatus.CANCELLED;
    }

    /** Lo cancela porque lo que falta por pagar lo dice ahora esa liquidación. */
    public void replaceWith(SettlementId settlement) {
        cancel();
        replacedBy = settlement;
    }

    /** La liquidación que lo sustituyó se ha anulado: vuelve a estar pendiente. */
    public void restore() {
        if (status != InstallmentStatus.CANCELLED || replacedBy == null) {
            throw new InvalidInstallmentStatusTransitionException("Este plazo no lo canceló ninguna liquidación.");
        }
        status = InstallmentStatus.PENDING;
        replacedBy = null;
    }

    public boolean isPending() {
        return status == InstallmentStatus.PENDING;
    }

    private void requirePending() {
        if (!isPending()) {
            throw new InvalidInstallmentStatusTransitionException(status == InstallmentStatus.PAID
                    ? "Este plazo ya está pagado." : "Este plazo está cancelado.");
        }
    }
}
