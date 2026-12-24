package com.gresk.modules.expense.domain.model;

import com.gresk.modules.expense.domain.exception.ExpenseRuleException;
import com.gresk.modules.expense.domain.model.valueobject.ArtistFee;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseDetails;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseDocument;
import com.gresk.shared.domain.id.PromoterId;
import lombok.Getter;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Un gasto de una producción apuntado por la promotora: {@code MISSING} → {@code REVIEW} → {@code APPROVED} → {@code PAID}. El caché de un
 * artista no es uno de estos: sale de su contrato (ver {@link ArtistFee}).
 */
@Getter
public final class Expense {

    private final ExpenseId id;
    private final PromoterId promoterId;
    private final UUID showId;
    private final Instant createdAt;
    private ExpenseDetails details;
    private ExpenseStatus status;
    /** {@code null} si no tiene. */
    private ExpenseDocument document;
    /** {@code null}, igual que la forma de pago, si no está pagado. */
    private LocalDate paidDate;
    private String paymentMethod;

    private Expense(ExpenseId id, PromoterId promoterId, UUID showId, Instant createdAt, ExpenseDetails details, ExpenseStatus status,
                    ExpenseDocument document, LocalDate paidDate, String paymentMethod) {
        this.id = id;
        this.promoterId = promoterId;
        this.showId = showId;
        this.createdAt = createdAt;
        this.details = details;
        this.status = status;
        this.document = document;
        this.paidDate = paidDate;
        this.paymentMethod = paymentMethod;
    }

    public static Expense create(PromoterId promoterId, UUID showId, ExpenseDetails details, Instant now) {
        return new Expense(ExpenseId.generate(), promoterId, showId, now, details,
                details.actualAmount() == null ? ExpenseStatus.MISSING : ExpenseStatus.REVIEW, null, null, null);
    }

    public static Expense reconstitute(ExpenseId id, PromoterId promoterId, UUID showId, Instant createdAt, ExpenseDetails details, ExpenseStatus status,
                                       ExpenseDocument document, LocalDate paidDate, String paymentMethod) {
        return new Expense(id, promoterId, showId, createdAt, details, status, document, paidDate, paymentMethod);
    }

    /**
     * Si cambia algo de la factura, hay que volver a revisarla.
     *
     * @param productionClosed con la producción cerrada solo se completa una factura que faltaba. Pasa en las que se cerraron antes de
     *                         existir este registro
     */
    public void change(ExpenseDetails changed, boolean productionClosed) {
        boolean sameMoney = details.sameMoney(changed);
        if (status == ExpenseStatus.PAID && !sameMoney) {
            throw new ExpenseRuleException("Este gasto ya está pagado. Deshaz el pago para cambiar los importes.");
        }
        if (productionClosed && status != ExpenseStatus.MISSING && !sameMoney) {
            throw new ExpenseRuleException("La producción ya está cerrada: los importes no se pueden cambiar.");
        }
        if (status != ExpenseStatus.PAID) {
            if (changed.actualAmount() == null) status = ExpenseStatus.MISSING;
            else if (status == ExpenseStatus.MISSING || !details.sameInvoice(changed)) status = ExpenseStatus.REVIEW;
        }
        details = changed;
    }

    public void approve() {
        if (status == ExpenseStatus.MISSING) throw new ExpenseRuleException("Falta el importe de la factura.");
        if (status != ExpenseStatus.REVIEW) throw new ExpenseRuleException("Este gasto ya está aprobado.");
        status = ExpenseStatus.APPROVED;
    }

    /** Un paso atrás: de pagado a aprobado, o de aprobado a por revisar. */
    public void reopen() {
        status = switch (status) {
            case PAID -> ExpenseStatus.APPROVED;
            case APPROVED -> ExpenseStatus.REVIEW;
            case MISSING, REVIEW -> throw new ExpenseRuleException("Este gasto todavía no está aprobado.");
        };
        paidDate = null;
        paymentMethod = null;
    }

    public void pay(LocalDate date, String method) {
        if (status != ExpenseStatus.APPROVED) {
            throw new ExpenseRuleException(details.beneficiary() + " no se puede pagar hasta que esté aprobado.");
        }
        status = ExpenseStatus.PAID;
        paidDate = date;
        paymentMethod = method;
    }

    public void requireDeletable() {
        if (status == ExpenseStatus.PAID) throw new ExpenseRuleException("Este gasto ya está pagado. Deshaz el pago antes de borrarlo.");
    }

    public void attach(ExpenseDocument document) {
        this.document = document;
    }

    /** Dónde está el fichero subido; {@code null} si no lo hay. */
    public String getUploadedKey() {
        return document == null ? null : document.key();
    }

    /** El fichero de un correo que tiene como factura; {@code null} si no es uno. */
    public UUID getEmailAttachmentId() {
        return document == null ? null : document.emailAttachmentId();
    }
}
