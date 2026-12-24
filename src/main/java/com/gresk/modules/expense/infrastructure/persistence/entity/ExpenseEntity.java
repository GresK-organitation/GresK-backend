package com.gresk.modules.expense.infrastructure.persistence.entity;

import com.gresk.modules.expense.domain.model.ExpenseStatus;
import com.gresk.modules.finance.api.CostSubcategory;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** Un gasto apuntado o, si tiene {@code contractId}, lo que se ha completado del caché de ese contrato. En ese caso su id es el del contrato. */
@Entity
@Table(name = "production_expenses")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class ExpenseEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "promoter_id", nullable = false, updatable = false) private UUID promoterId;
    @Column(name = "show_id", nullable = false, updatable = false) private UUID showId;
    @Column(name = "contract_id", updatable = false) private UUID contractId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CostSubcategory category;

    @Column(nullable = false) private String beneficiary;
    @Column(length = 500) private String concept;
    @Column(name = "budget_amount", precision = 12, scale = 2) private BigDecimal budgetAmount;
    @Column(name = "budget_percentage", precision = 5, scale = 2) private BigDecimal budgetPercentage;
    @Column(name = "actual_amount", precision = 12, scale = 2) private BigDecimal actualAmount;
    @Column(name = "vat_rate", precision = 8, scale = 4) private BigDecimal vatRate;
    @Column(name = "withholding_rate", precision = 8, scale = 4) private BigDecimal withholdingRate;
    @Column(name = "due_date") private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ExpenseStatus status;

    @Column(length = 500) private String note;
    @Column(name = "invoice_number", length = 100) private String invoiceNumber;
    @Column(length = 34) private String iban;
    @Column(name = "document_key", length = 500) private String documentKey;
    @Column(name = "document_name", length = 300) private String documentName;
    @Column(name = "email_attachment_id") private UUID emailAttachmentId;
    @Column(name = "paid_date") private LocalDate paidDate;
    @Column(name = "payment_method", length = 50) private String paymentMethod;
    @Column(name = "created_at", nullable = false, updatable = false) private Instant createdAt;
    @Column(name = "updated_at", nullable = false) private Instant updatedAt;

    @Version
    private Long version;

    public void update(ExpenseEntity changed) {
        category = changed.category;
        beneficiary = changed.beneficiary;
        concept = changed.concept;
        budgetAmount = changed.budgetAmount;
        budgetPercentage = changed.budgetPercentage;
        actualAmount = changed.actualAmount;
        vatRate = changed.vatRate;
        withholdingRate = changed.withholdingRate;
        dueDate = changed.dueDate;
        status = changed.status;
        note = changed.note;
        invoiceNumber = changed.invoiceNumber;
        iban = changed.iban;
        documentKey = changed.documentKey;
        documentName = changed.documentName;
        emailAttachmentId = changed.emailAttachmentId;
        paidDate = changed.paidDate;
        paymentMethod = changed.paymentMethod;
        updatedAt = changed.updatedAt;
    }
}
