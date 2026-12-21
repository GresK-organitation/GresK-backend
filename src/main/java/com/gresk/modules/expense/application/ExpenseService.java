package com.gresk.modules.expense.application;

import com.gresk.shared.domain.exception.ValidationException;
import com.gresk.modules.contract.application.usecase.UploadSignedPdfUseCase;
import com.gresk.modules.email.application.service.AttachmentScreeningService;
import com.gresk.modules.email.application.usecase.GetAttachmentDownloadUrlUseCase;
import com.gresk.modules.expense.domain.exception.ExpenseNotFoundException;
import com.gresk.modules.expense.domain.exception.ExpenseRuleException;
import com.gresk.modules.expense.domain.model.*;
import com.gresk.modules.expense.domain.port.out.ExpenseRepositoryPort;
import com.gresk.modules.expense.domain.service.ExpenseCalculator;
import com.gresk.modules.expense.domain.service.Iban;
import com.gresk.modules.finance.application.command.RecordInstallmentPaymentCommand;
import com.gresk.modules.finance.application.usecase.RecordInstallmentPaymentUseCase;
import com.gresk.modules.finance.domain.model.PaymentInstallment;
import com.gresk.modules.finance.domain.model.valueobject.CostSubcategory;
import com.gresk.modules.finance.domain.model.valueobject.WithholdingKind;
import com.gresk.modules.finance.domain.port.out.PaymentInstallmentRepositoryPort;
import com.gresk.modules.promoter.domain.model.valueobject.PromoterId;
import com.gresk.shared.domain.port.out.FileStoragePort;
import com.gresk.shared.domain.valueobject.Money;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.util.*;

/** Altas, cambios, aprobaciones y pagos de los gastos de una producción. */
@Service
@RequiredArgsConstructor
@Transactional
public class ExpenseService {

    private static final String KEY_PREFIX = "expenses/";
    private static final String BANK_TRANSFER = "Transferencia";

    private final ExpenseRepositoryPort            repository;
    private final ExpenseQueryService              query;
    private final RecordInstallmentPaymentUseCase  payInstallment;
    private final PaymentInstallmentRepositoryPort installments;
    private final FileStoragePort                  storage;
    private final AttachmentScreeningService       screening;
    private final GetAttachmentDownloadUrlUseCase  emailAttachmentUrl;
    private final UploadSignedPdfUseCase           signedContract;

    /** Datos editables. {@code budgetPercentage} es sobre la taquilla; {@code actualAmount} null = sin factura todavía. */
    public record Draft(CostSubcategory category, String beneficiary, String concept, BigDecimal budgetAmount,
                        BigDecimal budgetPercentage, BigDecimal actualAmount, BigDecimal vatRate, BigDecimal withholdingRate,
                        LocalDate dueDate, String note, String invoiceNumber, String iban, UUID emailAttachmentId) {}

    public UUID create(UUID showId, UUID promoterId, Draft d) {
        requireOpen(locked(showId, promoterId));
        UUID id = UUID.randomUUID();
        repository.save(apply(new ExpenseRecord(id, promoterId, showId, null, null, null, null, null, null, null, null,
                null, null, ExpenseStatus.MISSING, null, null, null, null, null, null, null, null), d));
        return id;
    }

    public void update(UUID showId, UUID id, UUID promoterId, Draft d) {
        ExpenseRegister register = locked(showId, promoterId);
        ExpenseView view = find(register, id);
        if (view.fromContract()) {
            updateArtist(register, view, promoterId, d);
            return;
        }
        ExpenseRecord current = record(id, promoterId);
        ExpenseRecord next = apply(current, d);
        if (current.status() == ExpenseStatus.PAID && !sameMoney(current, next)) {
            throw new ExpenseRuleException("Este gasto ya está pagado. Deshaz el pago para cambiar los importes.");
        }
        // Las producciones cerradas antes de existir este registro pueden tener facturas sin llegar: esas sí se completan.
        if (closed(register) && current.status() != ExpenseStatus.MISSING && !sameMoney(current, next)) {
            throw new ExpenseRuleException("La producción ya está cerrada: los importes no se pueden cambiar.");
        }
        repository.save(next);
    }

    /** Del caché solo se completan IVA, retención, IBAN y nota. El importe se cambia en el contrato o en su liquidación. */
    private void updateArtist(ExpenseRegister register, ExpenseView view, UUID promoterId, Draft d) {
        boolean taxesChange = !same(view.vatRate(), d.vatRate()) || !same(view.withholdingRate(), d.withholdingRate());
        if (taxesChange && closed(register)) {
            throw new ExpenseRuleException("La producción ya está cerrada: los impuestos no se pueden cambiar.");
        }
        if (taxesChange && view.paid().signum() > 0 && view.pending().signum() == 0) {
            throw new ExpenseRuleException("Este caché ya está pagado: los impuestos no se pueden cambiar.");
        }
        repository.save(new ExpenseRecord(view.id(), promoterId, view.showId(), view.id(), CostSubcategory.ARTIST_FEE,
                view.beneficiary(), view.concept(), null, null, null, rate(d.vatRate(), "IVA"),
                rate(d.withholdingRate(), "retención"), null, ExpenseStatus.APPROVED, text(d.note(), 500), null,
                Iban.normalize(d.iban()), null, null, null, null, null));
    }

    public void delete(UUID showId, UUID id, UUID promoterId) {
        ExpenseRegister register = locked(showId, promoterId);
        requireOpen(register);
        ExpenseView view = find(register, id);
        if (view.fromContract()) {
            throw new ExpenseRuleException("Este gasto viene de un contrato. Para quitarlo, cancela el contrato.");
        }
        if (view.status() == ExpenseStatus.PAID) {
            throw new ExpenseRuleException("Este gasto ya está pagado. Deshaz el pago antes de borrarlo.");
        }
        ExpenseRecord current = record(id, promoterId);
        repository.delete(id, promoterId);
        if (current.documentKey() != null) storage.delete(current.documentKey());
    }

    public void approve(UUID showId, UUID id, UUID promoterId) {
        ExpenseView view = find(locked(showId, promoterId), id);
        if (view.fromContract()) {
            throw new ExpenseRuleException("El caché se aprueba en la liquidación del artista.");
        }
        if (view.status() != ExpenseStatus.REVIEW) {
            throw new ExpenseRuleException(view.status() == ExpenseStatus.MISSING
                    ? "Falta el importe de la factura." : "Este gasto ya está aprobado.");
        }
        repository.save(record(id, promoterId).withStatus(ExpenseStatus.APPROVED, null, null));
    }

    /** Un paso atrás: pagado → aprobado, aprobado → por revisar. */
    public void reopen(UUID showId, UUID id, UUID promoterId) {
        ExpenseRegister register = locked(showId, promoterId);
        ExpenseView view = find(register, id);
        if (view.fromContract()) {
            throw new ExpenseRuleException("Los pagos de un artista se gestionan en su contrato.");
        }
        ExpenseStatus previous = switch (view.status()) {
            case PAID -> ExpenseStatus.APPROVED;
            case APPROVED -> ExpenseStatus.REVIEW;
            default -> throw new ExpenseRuleException("Este gasto todavía no está aprobado.");
        };
        if (previous == ExpenseStatus.REVIEW) requireOpen(register);
        repository.save(record(id, promoterId).withStatus(previous, null, null));
    }

    /** Anota como pagados varios gastos a la vez. O se anotan todos o ninguno. */
    public void pay(UUID showId, UUID promoterId, List<UUID> ids, LocalDate paidDate, String method) {
        if (ids == null || ids.isEmpty()) throw new ValidationException("INVALID_EXPENSE", "Elige al menos un gasto.");
        LocalDate date = paidDate != null ? paidDate : LocalDate.now();
        if (date.isAfter(LocalDate.now())) throw new ValidationException("INVALID_EXPENSE", "La fecha de pago no puede ser futura.");
        String how = method == null || method.isBlank() ? BANK_TRANSFER : text(method, 50);

        ExpenseRegister register = locked(showId, promoterId);
        for (UUID id : new LinkedHashSet<>(ids)) {
            ExpenseView e = find(register, id);
            if (e.status() == ExpenseStatus.PAID) throw new ExpenseRuleException(e.beneficiary() + " ya está pagado.");
            if (e.status() != ExpenseStatus.APPROVED || e.nextPayment() == null) {
                throw new ExpenseRuleException(e.beneficiary() + " no se puede pagar hasta que esté aprobado.");
            }
            if (e.iban() == null && BANK_TRANSFER.equalsIgnoreCase(how)) {
                throw new ExpenseRuleException("Falta el IBAN de " + e.beneficiary() + ".");
            }
            if (e.fromContract()) payArtist(register, e, promoterId, date, how);
            else repository.save(record(id, promoterId).withStatus(ExpenseStatus.PAID, date, how));
        }
    }

    private void payArtist(ExpenseRegister register, ExpenseView e, UUID promoterId, LocalDate date, String how) {
        UUID installment = e.nextPayment().installmentId();
        if (installment == null) {
            // El contrato no tenía plazos creados: se anota el resto del caché como uno.
            var st = e.contract().settlement();
            installment = installments.save(PaymentInstallment.scheduleBalance(PromoterId.of(promoterId.toString()),
                    e.id(), st == null ? null : st.id(),
                    new Money(ExpenseCalculator.remaining(e.contract()), register.production().currency()),
                    date, "Resto del caché")).getId().value();
        }
        BigDecimal rate = e.withholdingRate();
        WithholdingKind kind = rate == null || rate.signum() == 0 ? WithholdingKind.NONE
                : "IRNR_NON_RESIDENT".equals(e.contract().withholdingType()) ? WithholdingKind.IRNR_NON_RESIDENT
                : WithholdingKind.IRPF_DOMESTIC;
        payInstallment.execute(new RecordInstallmentPaymentCommand(installment.toString(), promoterId.toString(),
                date, how, kind, rate, null));
    }

    /** Copia los costes del simulador como gastos previstos. Solo si aún no se ha apuntado ninguno a mano. */
    public int importSimulator(UUID showId, UUID promoterId) {
        ExpenseRegister register = locked(showId, promoterId);
        requireOpen(register);
        if (register.expenses().stream().anyMatch(e -> !e.fromContract())) {
            throw new ExpenseRuleException("Esta producción ya tiene gastos apuntados.");
        }
        boolean hasArtist = !register.expenses().isEmpty();
        int count = 0;
        for (var cost : repository.simulatedCosts(showId)) {
            CostSubcategory category = category(cost.category());
            if (cost.amount() == null || cost.amount().signum() <= 0) continue;
            if (category == CostSubcategory.ARTIST_FEE && hasArtist) continue;
            String label = cost.label() == null || cost.label().isBlank() ? "Gasto previsto" : cost.label();
            create(showId, promoterId, new Draft(category, label, null, cost.amount(), null, null, null, null,
                    null, null, null, null, null));
            count++;
        }
        return count;
    }

    public void attachDocument(UUID showId, UUID id, UUID promoterId, String filename, String contentType, byte[] content) {
        ExpenseView view = find(locked(showId, promoterId), id);
        if (view.fromContract()) throw new ExpenseRuleException("El documento de este gasto es su contrato firmado.");
        String name = filename == null || filename.isBlank() ? "factura" : filename.replaceAll(".*[/\\\\]", "");
        if (name.length() > 300) name = name.substring(name.length() - 300);
        var verdict = screening.screen(name, content);
        if (!verdict.allowed()) throw new ValidationException("INVALID_EXPENSE", verdict.reason());

        ExpenseRecord current = record(id, promoterId);
        String key = KEY_PREFIX + promoterId + "/" + id + "/" + UUID.randomUUID();
        storage.put(key, content, contentType != null ? contentType : "application/octet-stream");
        repository.save(current.withDocument(key, name));
        if (current.documentKey() != null) storage.delete(current.documentKey());
    }

    /** Enlace temporal a la factura o al contrato firmado. */
    @Transactional(readOnly = true)
    public String documentUrl(UUID showId, UUID id, UUID promoterId) {
        ExpenseView view = find(query.register(showId, promoterId), id);
        if (view.fromContract()) return signedContract.downloadUrl(id.toString(), promoterId.toString());
        ExpenseRecord r = record(id, promoterId);
        if (r.documentKey() != null) {
            return storage.signedDownloadUrl(r.documentKey(), r.documentName(), Duration.ofMinutes(5)).url();
        }
        if (r.emailAttachmentId() != null) return emailAttachmentUrl.execute(r.emailAttachmentId(), promoterId).url();
        throw new ExpenseNotFoundException("Este gasto no tiene factura adjunta.");
    }

    // ── reglas ───────────────────────────────────────────────────────────────

    private ExpenseRecord apply(ExpenseRecord c, Draft d) {
        if (d.category() == null) throw new ValidationException("INVALID_EXPENSE", "Elige el tipo de gasto.");
        String beneficiary = text(d.beneficiary(), 255);
        if (beneficiary == null) throw new ValidationException("INVALID_EXPENSE", "Indica a quién hay que pagar.");
        BigDecimal budget = money(d.budgetAmount(), "previsto");
        BigDecimal percentage = budget != null ? null : rate(d.budgetPercentage(), "porcentaje de taquilla");
        BigDecimal actual = money(d.actualAmount(), "de la factura");
        if (budget == null && percentage == null && actual == null) {
            throw new ValidationException("INVALID_EXPENSE", "Indica el importe previsto o el de la factura.");
        }
        BigDecimal vat = rate(d.vatRate(), "IVA"), withholding = rate(d.withholdingRate(), "retención");

        ExpenseStatus status = c.status();
        if (status != ExpenseStatus.PAID) {
            boolean amountsChanged = !same(c.actualAmount(), actual) || !same(c.vatRate(), vat)
                    || !same(c.withholdingRate(), withholding);
            if (actual == null) status = ExpenseStatus.MISSING;
            else if (status == ExpenseStatus.MISSING || amountsChanged) status = ExpenseStatus.REVIEW;
        }

        String documentKey = c.documentKey(), documentName = c.documentName();
        UUID attachment = c.emailAttachmentId();
        if (d.emailAttachmentId() != null && !d.emailAttachmentId().equals(attachment)) {
            attachment = d.emailAttachmentId();
            documentName = repository.attachmentName(attachment, c.showId(), c.promoterId())
                    .orElseThrow(() -> new ValidationException("INVALID_EXPENSE", "Ese adjunto no es de esta producción."));
            documentKey = null;
        }
        return new ExpenseRecord(c.id(), c.promoterId(), c.showId(), null, d.category(), beneficiary, text(d.concept(), 500),
                budget, percentage, actual, vat, withholding, d.dueDate(), status, text(d.note(), 500),
                text(d.invoiceNumber(), 100), Iban.normalize(d.iban()), documentKey, documentName, attachment,
                c.paidDate(), c.paymentMethod());
    }

    private ExpenseRegister locked(UUID showId, UUID promoterId) {
        repository.lockProduction(showId, promoterId);
        return query.register(showId, promoterId);
    }

    private static ExpenseView find(ExpenseRegister register, UUID id) {
        return register.expenses().stream().filter(e -> e.id().equals(id)).findFirst()
                .orElseThrow(() -> new ExpenseNotFoundException("No encontramos ese gasto."));
    }

    private ExpenseRecord record(UUID id, UUID promoterId) {
        return repository.findRecord(id, promoterId)
                .orElseThrow(() -> new ExpenseNotFoundException("No encontramos ese gasto."));
    }

    private static boolean closed(ExpenseRegister register) {
        return register.production().closing() != null;
    }

    private static void requireOpen(ExpenseRegister register) {
        if (closed(register)) {
            throw new ExpenseRuleException("La producción ya está cerrada: solo puedes pagar lo que queda pendiente.");
        }
    }

    private static boolean sameMoney(ExpenseRecord a, ExpenseRecord b) {
        return same(a.actualAmount(), b.actualAmount()) && same(a.vatRate(), b.vatRate())
                && same(a.withholdingRate(), b.withholdingRate()) && same(a.budgetAmount(), b.budgetAmount())
                && same(a.budgetPercentage(), b.budgetPercentage());
    }

    private static boolean same(BigDecimal a, BigDecimal b) {
        return a == null || b == null ? a == b : a.compareTo(b) == 0;
    }

    private static BigDecimal money(BigDecimal value, String what) {
        if (value == null) return null;
        if (value.signum() < 0 || value.precision() - value.scale() > 9) {
            throw new ValidationException("INVALID_EXPENSE", "El importe " + what + " no es válido.");
        }
        return value.setScale(2, java.math.RoundingMode.HALF_UP);
    }

    private static BigDecimal rate(BigDecimal value, String what) {
        if (value == null) return null;
        if (value.signum() < 0 || value.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new ValidationException("INVALID_EXPENSE", "El " + what + " debe estar entre 0 y 100 %.");
        }
        return value;
    }

    private static String text(String value, int max) {
        if (value == null || value.isBlank()) return null;
        String clean = value.trim();
        if (clean.length() > max) throw new ValidationException("INVALID_EXPENSE", "Uno de los textos es demasiado largo (máximo " + max + " caracteres).");
        return clean;
    }

    private static CostSubcategory category(String simulated) {
        return switch (simulated == null ? "" : simulated) {
            case "VENUE_RENTAL" -> CostSubcategory.VENUE_RENTAL;
            case "ARTIST_FEES" -> CostSubcategory.ARTIST_FEE;
            case "PRODUCTION_TECHNICAL" -> CostSubcategory.PRODUCTION;
            case "INSURANCE" -> CostSubcategory.INSURANCE;
            case "TICKETING_FEES" -> CostSubcategory.TICKETING_COMMISSION;
            default -> CostSubcategory.OTHER;
        };
    }
}
