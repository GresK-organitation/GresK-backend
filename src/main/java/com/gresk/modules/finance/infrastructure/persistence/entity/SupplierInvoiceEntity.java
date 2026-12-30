package com.gresk.modules.finance.infrastructure.persistence.entity;

import com.gresk.modules.finance.domain.model.SupplierInvoiceStatus;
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
import java.time.LocalDate;
import java.util.UUID;

/** Una factura recibida. Sus datos son los del papel: solo cambia en qué punto está. */
@Entity
@Table(name = "supplier_invoices")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class SupplierInvoiceEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "promoter_id", nullable = false, updatable = false) private UUID promoterId;
    @Column(name = "linked_event_id", nullable = false, updatable = false) private UUID eventId;
    @Column(name = "linked_cost_line_id", nullable = false, updatable = false) private UUID costLineId;
    @Column(name = "supplier_name", updatable = false) private String supplierName;
    @Column(name = "supplier_tax_id", updatable = false, length = 50) private String supplierTaxId;
    @Column(name = "supplier_address", updatable = false, length = 500) private String supplierAddress;
    @Column(name = "supplier_country", updatable = false, length = 2) private String supplierCountry;
    @Column(name = "supplier_email", updatable = false) private String supplierEmail;
    @Column(name = "supplier_invoice_number", updatable = false, length = 100) private String supplierInvoiceNumber;
    @Column(nullable = false, updatable = false, precision = 12, scale = 2) private BigDecimal amount;
    @Column(name = "tax_amount", nullable = false, updatable = false, precision = 12, scale = 2) private BigDecimal taxAmount;
    @Column(nullable = false, updatable = false, precision = 14, scale = 2) private BigDecimal total;
    @Column(nullable = false, updatable = false, length = 3) private String currency;
    @Column(name = "issue_date", updatable = false) private LocalDate issueDate;
    @Column(name = "due_date", updatable = false) private LocalDate dueDate;
    @Column(name = "budgeted_amount_snapshot", updatable = false, precision = 12, scale = 2) private BigDecimal budgetedAmount;
    @Column(name = "deviation_percentage", updatable = false, precision = 20, scale = 2) private BigDecimal deviationPercentage;
    @Column(name = "deviation_exceeds_threshold", nullable = false, updatable = false) private boolean deviationExceedsThreshold;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SupplierInvoiceStatus status;

    @Column(name = "dispute_reason", length = 500) private String disputeReason;

    @Version
    private Long version;

    public void update(SupplierInvoiceEntity changed) {
        status = changed.status;
        disputeReason = changed.disputeReason;
    }
}
