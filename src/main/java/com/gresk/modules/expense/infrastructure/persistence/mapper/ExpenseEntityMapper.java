package com.gresk.modules.expense.infrastructure.persistence.mapper;

import com.gresk.modules.expense.domain.model.valueobject.ArtistFeeExtras;
import com.gresk.modules.expense.domain.model.Expense;
import com.gresk.modules.expense.domain.model.ExpenseId;
import com.gresk.modules.expense.domain.model.ExpenseStatus;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseDetails;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseDocument;
import com.gresk.modules.expense.infrastructure.persistence.entity.ExpenseEntity;
import com.gresk.modules.finance.api.CostSubcategory;
import com.gresk.shared.domain.id.PromoterId;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class ExpenseEntityMapper {

    public Expense toDomain(ExpenseEntity entity) {
        ExpenseDetails details = new ExpenseDetails(entity.getCategory(), entity.getBeneficiary(), entity.getConcept(), entity.getBudgetAmount(),
                entity.getBudgetPercentage(), entity.getActualAmount(), entity.getVatRate(), entity.getWithholdingRate(), entity.getDueDate(),
                entity.getNote(), entity.getInvoiceNumber(), entity.getIban());
        ExpenseDocument document = entity.getDocumentKey() == null && entity.getEmailAttachmentId() == null ? null
                : new ExpenseDocument(entity.getDocumentKey(), entity.getDocumentName(), entity.getEmailAttachmentId());
        return Expense.reconstitute(new ExpenseId(entity.getId()), PromoterId.of(entity.getPromoterId()), entity.getShowId(), entity.getCreatedAt(),
                details, entity.getStatus(), document, entity.getPaidDate(), entity.getPaymentMethod());
    }

    public ArtistFeeExtras toExtras(ExpenseEntity entity) {
        return new ArtistFeeExtras(entity.getContractId(), PromoterId.of(entity.getPromoterId()), entity.getShowId(), entity.getBeneficiary(),
                entity.getConcept(), entity.getVatRate(), entity.getWithholdingRate(), entity.getIban(), entity.getNote());
    }

    public ExpenseEntity toEntity(Expense expense, Instant now) {
        ExpenseDetails details = expense.getDetails();
        ExpenseDocument document = expense.getDocument();
        return ExpenseEntity.builder()
                .id(expense.getId().value()).promoterId(expense.getPromoterId().value()).showId(expense.getShowId())
                .category(details.category()).beneficiary(details.beneficiary()).concept(details.concept())
                .budgetAmount(details.budgetAmount()).budgetPercentage(details.budgetPercentage()).actualAmount(details.actualAmount())
                .vatRate(details.vatRate()).withholdingRate(details.withholdingRate()).dueDate(details.dueDate()).status(expense.getStatus())
                .note(details.note()).invoiceNumber(details.invoiceNumber()).iban(details.iban())
                .documentKey(document == null ? null : document.key()).documentName(document == null ? null : document.name())
                .emailAttachmentId(document == null ? null : document.emailAttachmentId())
                .paidDate(expense.getPaidDate()).paymentMethod(expense.getPaymentMethod()).createdAt(expense.getCreatedAt()).updatedAt(now)
                .build();
    }

    /** El estado no se usa: el de un caché sale de su contrato, pero la columna es obligatoria. */
    public ExpenseEntity toEntity(ArtistFeeExtras extras, Instant now) {
        return ExpenseEntity.builder()
                .id(extras.contractId()).contractId(extras.contractId()).promoterId(extras.promoterId().value()).showId(extras.showId())
                .category(CostSubcategory.ARTIST_FEE).beneficiary(extras.beneficiary()).concept(extras.concept()).status(ExpenseStatus.APPROVED)
                .vatRate(extras.vatRate()).withholdingRate(extras.withholdingRate()).iban(extras.iban()).note(extras.note())
                .createdAt(now).updatedAt(now)
                .build();
    }
}
