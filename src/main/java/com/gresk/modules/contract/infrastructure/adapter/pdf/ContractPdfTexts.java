package com.gresk.modules.contract.infrastructure.adapter.pdf;

import com.gresk.modules.contract.domain.model.ContractType;
import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import com.gresk.modules.contract.domain.model.valueobject.ContractTerms;
import com.gresk.modules.contract.domain.model.valueobject.PaymentTerm;
import com.gresk.modules.contract.domain.model.valueobject.PerformanceDetails;
import com.gresk.modules.contract.domain.model.valueobject.WithholdingTax;
import com.gresk.modules.contract.domain.service.ContractTokens;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Cómo se dice cada dato en el PDF. */
final class ContractPdfTexts {

    static final String BLANK = "________";

    private ContractPdfTexts() {}

    static String title(ContractType type) {
        return "CONTRATO DE " + switch (type) {
            case PERFORMANCE -> "ACTUACIÓN EN DIRECTO";
            case REPRESENTATION -> "REPRESENTACIÓN ARTÍSTICA";
            case TICKETING -> "VENTA DE ENTRADAS";
            case PRIVATE_FESTIVAL -> "FESTIVAL PRIVADO";
        };
    }

    static String party(ContractParty party) {
        if (party == null) return BLANK;
        StringBuilder text = new StringBuilder();
        line(text, "", party.name());
        line(text, "NIF/CIF: ", party.taxId());
        line(text, "", party.address());
        if (party.signatoryName() != null) {
            line(text, "Firma: ", party.signatoryName() + (party.signatoryRole() != null ? ", " + party.signatoryRole() : ""));
        }
        line(text, "", party.email());
        return text.isEmpty() ? BLANK : text.toString().trim();
    }

    static List<String> performance(PerformanceDetails performance) {
        List<String> lines = new ArrayList<>();
        if (performance.venue() != null) lines.add("Recinto: " + performance.venue());
        if (performance.eventDate() != null) lines.add("Fecha: " + ContractTokens.longDate(performance.eventDate()));
        if (performance.showTime() != null) lines.add("Horario: " + performance.showTime());
        if (performance.durationMinutes() != null) lines.add("Duración aproximada: " + performance.durationMinutes() + " minutos");
        return lines;
    }

    static List<String> payment(PaymentTerm payment) {
        return List.of(orEmpty(payment.description()), percentage(payment.percentage()), orEmpty(payment.method()));
    }

    static String withholding(WithholdingTax tax, String currency) {
        String name = switch (tax.type()) {
            case IRPF_DOMESTIC -> "Retención IRPF";
            case IRNR_NON_RESIDENT -> "Retención IRNR";
            case EU_REVERSE_CHARGE -> "Inversión del sujeto pasivo (UE)";
            case NONE -> "Sin retención";
        };
        String rate = tax.ratePercentage() == null ? "" : " " + percentage(tax.ratePercentage());
        String amount = tax.withheldAmount() == null ? "" : ": " + ContractTokens.money(tax.withheldAmount(), currency);
        return name + rate + amount;
    }

    static String placeAndDate(ContractTerms terms) {
        String city = terms.city() != null ? terms.city() : BLANK;
        String date = terms.date() != null ? ContractTokens.longDate(terms.date()) : BLANK;
        String jurisdiction = terms.jurisdiction() != null ? " · Jurisdicción: " + terms.jurisdiction() : "";
        return "En " + city + ", a " + date + jurisdiction;
    }

    private static String percentage(BigDecimal value) {
        return value == null ? "" : value.stripTrailingZeros().toPlainString() + " %";
    }

    private static String orEmpty(String text) {
        return text == null ? "" : text;
    }

    private static void line(StringBuilder text, String label, String value) {
        if (value != null) text.append(label).append(value).append('\n');
    }
}
