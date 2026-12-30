package com.gresk.modules.contract.domain.model.valueobject;

import com.gresk.modules.contract.domain.exception.InvalidContractDataException;
import com.gresk.modules.contract.domain.exception.InvalidContractLayoutException;
import com.gresk.shared.domain.LinkStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ContractTermsTest {

    private static FinancialTerms fee(String amount, String currency) {
        return new FinancialTerms(amount == null ? null : new BigDecimal(amount), currency, null, null);
    }

    private static WithholdingTax tax(WithholdingTaxType type, String rate) {
        return new WithholdingTax(type, rate == null ? null : new BigDecimal(rate), new BigDecimal("1.005"), new BigDecimal("1.015"), " ");
    }

    @Test
    void loQueQuedaVacio_noSeGuarda() {
        ContractParty blank = new ContractParty(" ", "", null, null, null, null, null, true);
        ContractTerms terms = new ContractTerms(blank, blank, new PerformanceDetails(" ", null, null, ""),
                new FinancialTerms(null, "USD", List.of(), WithholdingTax.none()), null, " ", "", null);
        assertThat(terms).isEqualTo(new ContractTerms(null, null, null, null, List.of(), null, null, null));
        assertThat(terms.counterpartyName()).isNull();
        assertThat(terms.feeAmount()).isNull();
    }

    @Test
    void conUnSoloDato_seConserva() {
        assertThat(new ContractParty(null, null, null, null, null, "a@example.com", null, true).orNull()).isNotNull();
        assertThat(new ContractParty(null, null, null, null, null, null, null, false).orNull()).as("no residente").isNotNull();
        assertThat(new PerformanceDetails(null, null, 90, null).orNull()).isNotNull();
        assertThat(fee("0", null).orNull()).isNotNull();
        assertThat(new FinancialTerms(null, null, null, tax(WithholdingTaxType.IRPF_DOMESTIC, null)).orNull()).isNotNull();
    }

    @Test
    void elDinero_vaEnCentimosYEnUnaMonedaQueExiste() {
        assertThat(fee("10.005", null).feeAmount()).isEqualTo("10.00");
        assertThat(fee("10", " ").feeCurrency()).isEqualTo("EUR");
        assertThat(fee("10", " usd ").feeCurrency()).isEqualTo("USD");
        assertThatThrownBy(() -> fee("10", "XYZW")).isInstanceOf(InvalidContractDataException.class).hasMessageContaining("XYZW");
        assertThatThrownBy(() -> fee("-1", "EUR")).isInstanceOf(InvalidContractDataException.class);
    }

    @Test
    void laRetencion_vaDe0A100_salvoQueNoSeAplique() {
        WithholdingTax tax = tax(WithholdingTaxType.IRPF_DOMESTIC, "100");
        assertThat(tax.taxBase()).isEqualTo("1.00");
        assertThat(tax.withheldAmount()).isEqualTo("1.02");
        assertThat(tax.exemptionReason()).isNull();
        for (String rate : List.of("-0.01", "100.01")) {
            assertThatThrownBy(() -> tax(WithholdingTaxType.IRNR_NON_RESIDENT, rate)).isInstanceOf(InvalidContractDataException.class);
            assertThat(tax(null, rate).applies()).isFalse();
        }
    }

    @Test
    void elAspecto_tieneValoresPorDefectoYLimites() {
        ContractLayout layout = new ContractLayout(" ", null, " Pie ", null, null, null, "#ff3b00", true);
        assertThat(layout).isEqualTo(new ContractLayout(null, null, "Pie", null, LogoPosition.LEFT, LogoSize.MEDIUM, "#FF3B00", true));
        assertThat(CompanyBranding.none().accentColor()).isEqualTo(ContractLayout.DEFAULT_COLOR);
        assertThatThrownBy(() -> new CompanyBranding(null, "rojo", null)).isInstanceOf(InvalidContractLayoutException.class);
        assertThatThrownBy(() -> new CompanyBranding(null, null, "x".repeat(501))).isInstanceOf(InvalidContractLayoutException.class);
    }

    @Test
    void losVinculos_conservanArtistaYRider() {
        UUID id = UUID.randomUUID();
        ContractLinks links = new ContractLinks(null, null, null, id, id);
        assertThat(links.status()).isEqualTo(LinkStatus.UNASSIGNED);
        assertThat(links.toShow(id, id)).isEqualTo(new ContractLinks(id, id, LinkStatus.LINKED, id, id));
        assertThat(links.toShow(id, id).toEvent(id)).isEqualTo(new ContractLinks(null, id, LinkStatus.LINKED, id, id));
        assertThat(links.toShow(id, id).general()).isEqualTo(new ContractLinks(null, null, LinkStatus.GENERAL, id, id));
        assertThat(links.toShow(id, id).unassigned()).isEqualTo(links);
    }
}
