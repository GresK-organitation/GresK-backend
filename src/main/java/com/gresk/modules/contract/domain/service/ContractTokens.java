package com.gresk.modules.contract.domain.service;

import com.gresk.modules.contract.domain.model.Contract;
import com.gresk.modules.contract.domain.model.valueobject.ContractParty;
import com.gresk.modules.contract.domain.model.valueobject.ContractTerms;
import com.gresk.modules.contract.domain.model.valueobject.FinancialTerms;
import com.gresk.modules.contract.domain.model.valueobject.PerformanceDetails;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Currency;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Los datos que se escriben entre corchetes en una cláusula («[Recinto]») y se sustituyen al enseñar el contrato. La misma lista está
 * en el frontend ({@code components/promoter/contract/tokens.ts}).
 */
public final class ContractTokens {

    private static final Locale ES = Locale.of("es", "ES");
    private static final DateTimeFormatter LONG_DATE = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", ES);
    private static final String BLANK = "________";

    private ContractTokens() {}

    /** Lo que falta por rellenar queda como un hueco. */
    public static String resolve(String text, Contract contract, String artistName) {
        if (text == null || text.indexOf('[') < 0) return text;
        String result = text;
        for (var token : values(contract.getTerms(), artistName).entrySet()) {
            String value = token.getValue();
            result = result.replace("[" + token.getKey() + "]", value == null || value.isBlank() ? BLANK : value);
        }
        return result;
    }

    public static String longDate(LocalDate date) {
        return date == null ? null : date.format(LONG_DATE);
    }

    public static String money(BigDecimal amount, String currency) {
        if (amount == null) return null;
        NumberFormat format = NumberFormat.getCurrencyInstance(ES);
        format.setCurrency(Currency.getInstance(currency));
        return format.format(amount);
    }

    private static Map<String, String> values(ContractTerms terms, String artistName) {
        ContractParty a = terms.partyA();
        ContractParty b = terms.partyB();
        PerformanceDetails performance = terms.performance();
        FinancialTerms financial = terms.financial();
        Map<String, String> values = new LinkedHashMap<>();
        values.put("Tu empresa", a == null ? null : a.name());
        values.put("NIF de tu empresa", a == null ? null : a.taxId());
        values.put("Contraparte", terms.counterpartyName());
        values.put("NIF de la contraparte", b == null ? null : b.taxId());
        values.put("Artista", artistName != null ? artistName : terms.counterpartyName());
        values.put("Recinto", performance == null ? null : performance.venue());
        values.put("Fecha de la actuación", performance == null ? null : longDate(performance.eventDate()));
        values.put("Hora", performance == null ? null : performance.showTime());
        values.put("Duración", performance == null || performance.durationMinutes() == null ? null : performance.durationMinutes() + " minutos");
        values.put("Caché", financial == null ? null : money(financial.feeAmount(), financial.feeCurrency()));
        values.put("Ciudad de firma", terms.city());
        values.put("Jurisdicción", terms.jurisdiction());
        return values;
    }
}
