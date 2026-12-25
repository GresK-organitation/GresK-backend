package com.gresk.modules.expense.domain.model;

import com.gresk.modules.expense.domain.exception.ExpenseRuleException;
import com.gresk.modules.expense.domain.exception.InvalidExpenseException;
import com.gresk.modules.expense.domain.exception.InvalidIbanException;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseDetails;
import com.gresk.modules.expense.domain.model.valueobject.ExpenseDocument;
import com.gresk.modules.finance.api.CostSubcategory;
import com.gresk.shared.domain.id.PromoterId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExpenseTest {

    private static final LocalDate PAID_ON = LocalDate.of(2026, 5, 1);

    @Test
    void sinFactura_porRevisar_aprobado_pagado_yVuelta() {
        Expense expense = expense(details("1000", null, null));
        assertThat(expense.getStatus()).isEqualTo(ExpenseStatus.MISSING);
        assertThatThrownBy(expense::approve).isInstanceOf(ExpenseRuleException.class).hasMessageContaining("Falta el importe");

        expense.change(details("1000", "1200", "21"), false);
        assertThat(expense.getStatus()).isEqualTo(ExpenseStatus.REVIEW);
        assertThatThrownBy(() -> expense.pay(PAID_ON, "Efectivo")).isInstanceOf(ExpenseRuleException.class);
        assertThatThrownBy(expense::reopen).isInstanceOf(ExpenseRuleException.class);

        expense.approve();
        assertThatThrownBy(expense::approve).isInstanceOf(ExpenseRuleException.class).hasMessageContaining("ya está aprobado");
        expense.pay(PAID_ON, "Efectivo");
        assertThat(expense.getStatus()).isEqualTo(ExpenseStatus.PAID);
        assertThat(expense.getPaidDate()).isEqualTo(PAID_ON);
        assertThatThrownBy(expense::requireDeletable).isInstanceOf(ExpenseRuleException.class);

        expense.reopen();
        assertThat(expense.getStatus()).isEqualTo(ExpenseStatus.APPROVED);
        assertThat(expense.getPaidDate()).isNull();
        assertThat(expense.getPaymentMethod()).isNull();
        expense.reopen();
        assertThat(expense.getStatus()).isEqualTo(ExpenseStatus.REVIEW);
    }

    @Test
    void cambiarLaFactura_obligaARevisarla_yCambiarLoPrevistoNo() {
        Expense expense = expense(details("1000", "1200", "21"));
        expense.approve();

        expense.change(details("900", "1200.00", "21.0"), false);
        assertThat(expense.getStatus()).isEqualTo(ExpenseStatus.APPROVED);
        expense.change(details("900", "1200", "10"), false);
        assertThat(expense.getStatus()).isEqualTo(ExpenseStatus.REVIEW);
        expense.change(details("900", null, null), false);
        assertThat(expense.getStatus()).isEqualTo(ExpenseStatus.MISSING);
    }

    @Test
    void pagado_noDejaCambiarImportes_peroSiElResto() {
        Expense expense = expense(details("1000", "1200", null));
        expense.approve();
        expense.pay(PAID_ON, "Efectivo");

        assertThatThrownBy(() -> expense.change(details("1000", "1300", null), false)).isInstanceOf(ExpenseRuleException.class);
        ExpenseDetails renamed = ExpenseDetails.of(CostSubcategory.OTHER, "Otro nombre", null, new BigDecimal("1000"), null, new BigDecimal("1200"), null,
                null, null, "nota", null, null);
        expense.change(renamed, true);
        assertThat(expense.getDetails().beneficiary()).isEqualTo("Otro nombre");
        assertThat(expense.getStatus()).isEqualTo(ExpenseStatus.PAID);
    }

    @Test
    void conLaProduccionCerrada_soloSeCompletaLaFacturaQueFaltaba() {
        Expense expense = expense(details("100", null, null));
        expense.change(details("100", "90", null), true);
        assertThat(expense.getStatus()).isEqualTo(ExpenseStatus.REVIEW);
        assertThatThrownBy(() -> expense.change(details("100", "95", null), true)).isInstanceOf(ExpenseRuleException.class)
                .hasMessageContaining("cerrada");
    }

    @Test
    void laFacturaSeSubeOLlegaPorCorreo_peroNuncaLasDosCosas() {
        Expense expense = expense(details("100", null, null));
        assertThat(expense.getUploadedKey()).isNull();
        expense.attach(ExpenseDocument.uploaded("clave", "a.pdf"));
        assertThat(expense.getUploadedKey()).isEqualTo("clave");
        UUID attachment = UUID.randomUUID();
        expense.attach(ExpenseDocument.received(attachment, "b.pdf"));
        assertThat(expense.getUploadedKey()).isNull();
        assertThat(expense.getEmailAttachmentId()).isEqualTo(attachment);
    }

    @ParameterizedTest
    @CsvSource({"-1,", "1000000000,", ",101", ",-1", ","})
    void importesYTipos_seComprueban(BigDecimal budget, BigDecimal percentage) {
        assertThatThrownBy(() -> ExpenseDetails.of(CostSubcategory.OTHER, "Sala", null, budget, percentage, null, null, null, null, null, null, null))
                .isInstanceOf(InvalidExpenseException.class);
    }

    @Test
    void hacenFaltaCategoriaYBeneficiario_yLosTextosTienenTope() {
        BigDecimal ten = BigDecimal.TEN;
        assertThatThrownBy(() -> ExpenseDetails.planned(null, "Sala", ten)).hasMessageContaining("tipo de gasto");
        assertThatThrownBy(() -> ExpenseDetails.planned(CostSubcategory.OTHER, "  ", ten)).hasMessageContaining("a quién");
        assertThatThrownBy(() -> ExpenseDetails.planned(CostSubcategory.OTHER, "x".repeat(256), ten)).hasMessageContaining("máximo 255");
    }

    @Test
    void conImportePrevisto_elPorcentajeNoCuenta() {
        ExpenseDetails details = ExpenseDetails.of(CostSubcategory.OTHER, " Sala ", null, new BigDecimal("10.005"), BigDecimal.TEN, null, null, null, null,
                " ", null, null);
        assertThat(details.budgetAmount()).isEqualTo(new BigDecimal("10.01"));
        assertThat(details.budgetPercentage()).isNull();
        assertThat(details.beneficiary()).isEqualTo("Sala");
        assertThat(details.note()).isNull();
    }

    @Test
    void iban_seGuardaLimpio() {
        assertThat(withIban("es91 2100-0418 4502 0005 1332").iban()).isEqualTo("ES9121000418450200051332");
        assertThat(withIban("  ").iban()).isNull();
    }

    @ParameterizedTest
    @ValueSource(strings = {"ES9121000418450200051333", "ES91210004184502000513", "9121000418450200051332", "hola"})
    void iban_incorrecto(String iban) {
        assertThatThrownBy(() -> withIban(iban)).isInstanceOf(InvalidIbanException.class);
    }

    private static ExpenseDetails withIban(String iban) {
        return ExpenseDetails.of(CostSubcategory.OTHER, "Sala", null, BigDecimal.TEN, null, null, null, null, null, null, null, iban);
    }

    private static Expense expense(ExpenseDetails details) {
        return Expense.create(PromoterId.of(UUID.randomUUID()), UUID.randomUUID(), details, Instant.EPOCH);
    }

    private static ExpenseDetails details(String budget, String actual, String vat) {
        return ExpenseDetails.of(CostSubcategory.OTHER, "Sala", null, number(budget), null, number(actual), number(vat), null, null, null, null, null);
    }

    private static BigDecimal number(String value) {
        return value == null ? null : new BigDecimal(value);
    }
}
