package com.gresk.modules.finance.infrastructure.persistence.entity;

import com.gresk.modules.finance.domain.model.InvoiceStatus;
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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** Una factura emitida. De una ya guardada solo se escribe el estado; un disparador de la base de datos impide cambiar lo demás. */
@Entity
@Table(name = "invoices")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class InvoiceEntity {

    @Id
    @Column(columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "promoter_id", nullable = false, updatable = false) private UUID promoterId;
    @Column(name = "linked_event_id", nullable = false, updatable = false) private UUID eventId;
    @Column(name = "invoice_number", nullable = false, updatable = false, length = 30) private String number;

    @Column(name = "issuer_name", updatable = false) private String issuerName;
    @Column(name = "issuer_tax_id", updatable = false, length = 50) private String issuerTaxId;
    @Column(name = "issuer_address", updatable = false, length = 500) private String issuerAddress;
    @Column(name = "issuer_country", updatable = false, length = 2) private String issuerCountry;
    @Column(name = "issuer_email", updatable = false) private String issuerEmail;

    @Column(name = "recipient_name", updatable = false) private String recipientName;
    @Column(name = "recipient_tax_id", updatable = false, length = 50) private String recipientTaxId;
    @Column(name = "recipient_address", updatable = false, length = 500) private String recipientAddress;
    @Column(name = "recipient_country", updatable = false, length = 2) private String recipientCountry;
    @Column(name = "recipient_email", updatable = false) private String recipientEmail;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false, updatable = false)
    private List<InvoiceLineJson> lines;

    @Column(nullable = false, updatable = false, precision = 12, scale = 2) private BigDecimal subtotal;
    @Column(name = "tax_amount", nullable = false, updatable = false, precision = 12, scale = 2) private BigDecimal taxAmount;
    @Column(nullable = false, updatable = false, precision = 12, scale = 2) private BigDecimal total;
    @Column(nullable = false, updatable = false, length = 3) private String currency;
    @Column(name = "issue_date", updatable = false) private LocalDate issueDate;
    @Column(name = "due_date", updatable = false) private LocalDate dueDate;

    @Column(name = "rectified_invoice_id", updatable = false) private UUID rectifiedInvoiceId;
    @Column(name = "rectified_invoice_number", updatable = false, length = 30) private String rectifiedInvoiceNumber;
    @Column(name = "rectified_issue_date", updatable = false) private LocalDate rectifiedIssueDate;
    @Column(name = "rectification_reason", updatable = false, length = 500) private String rectificationReason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InvoiceStatus status;

    @Version
    private Long version;

    public void update(InvoiceEntity changed) {
        status = changed.status;
    }
}
