package com.gresk.modules.finance.infrastructure.persistence.entity;

import com.gresk.modules.finance.domain.model.valueobject.InvoiceSeries;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

/** Una fila por promotora, serie y año. Se lee siempre bloqueada. */
@Entity
@Table(name = "invoice_counters")
@IdClass(InvoiceCounterEntity.Key.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InvoiceCounterEntity {

    @Id @Column(name = "promoter_id") private UUID promoterId;
    @Id @Enumerated(EnumType.STRING) @Column(length = 20) private InvoiceSeries series;
    @Id private int year;

    @Column(name = "last_number", nullable = false) private int lastNumber;
    @Column(name = "last_issue_date") private LocalDate lastIssueDate;

    public void advance(int number, LocalDate issueDate) {
        lastNumber = number;
        lastIssueDate = issueDate;
    }

    public record Key(UUID promoterId, InvoiceSeries series, int year) implements Serializable {}
}
