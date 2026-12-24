package com.gresk.modules.expense.infrastructure.web.dto;

import com.gresk.modules.expense.domain.model.ExpenseStatus;
import com.gresk.modules.finance.api.CostSubcategory;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/** {@code budget} y {@code actual} van sin IVA; {@code total}, {@code paid} y {@code pending}, con impuestos. */
public record ExpenseResponse(
        UUID id, UUID showId,
        @Schema(description = "Es el caché de un artista. Aquí solo se completan IVA, retención, IBAN y nota") boolean fromContract,
        CostSubcategory category, String beneficiary, String concept, BigDecimal budget, BigDecimal budgetPercentage, BigDecimal actual,
        BigDecimal vatRate, BigDecimal vatAmount, BigDecimal withholdingRate, BigDecimal withholdingAmount, BigDecimal total, BigDecimal paid,
        BigDecimal pending, NextPayment nextPayment, LocalDate dueDate, boolean overdue, ExpenseStatus status, String note, String invoiceNumber,
        String iban, String documentName, LocalDate paidDate, String paymentMethod, ArtistContract contract) {

    @Schema(name = "ExpenseNextPayment")
    public record NextPayment(BigDecimal amount, String label, UUID installmentId) {}

    @Schema(name = "ExpenseArtistContract")
    public record ArtistContract(UUID contractId, UUID showId, String reference, String contractStatus, String artistName, BigDecimal fee,
                                 String withholdingType, BigDecimal withholdingRate, boolean signedPdf, Settlement settlement,
                                 List<Installment> installments) {}

    @Schema(name = "ExpenseSettlement")
    public record Settlement(UUID id, String status, String dealType, BigDecimal netBoxOffice, BigDecimal guaranteed, BigDecimal percentageComponent,
                             BigDecimal payable) {}

    @Schema(name = "ExpenseInstallment")
    public record Installment(UUID id, String purpose, String description, BigDecimal amount, LocalDate dueDate, String status, LocalDate paidDate,
                              BigDecimal withheld) {}
}
